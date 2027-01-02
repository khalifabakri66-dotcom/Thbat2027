package com.interlinksudan.thbat2027.data.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.SudanCities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class DeviceLocationResult(
    val city: City,
    val latitude: Double,
    val longitude: Double,
    val areaLabel: String?
)

sealed interface LocationLookup {
    data class Success(val value: DeviceLocationResult) : LocationLookup
    data object Disabled : LocationLookup
    data object Unavailable : LocationLookup
    data class Failed(val reason: String) : LocationLookup
}

interface LocationDataSource {
    fun isLocationEnabled(): Boolean
    suspend fun resolveCurrentLocation(hasFineLocation: Boolean): LocationLookup
}

class LocationRepository(context: Context) : LocationDataSource {
    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)

    override fun isLocationEnabled(): Boolean {
        val manager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) manager.isLocationEnabled
            else manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

    @Suppress("MissingPermission")
    override suspend fun resolveCurrentLocation(hasFineLocation: Boolean): LocationLookup {
        if (!isLocationEnabled()) return LocationLookup.Disabled
        return try {
            val request = CurrentLocationRequest.Builder()
                .setPriority(if (hasFineLocation) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                .setMaxUpdateAgeMillis(10_000L)
                .setDurationMillis(20_000L)
                .build()
            val token = CancellationTokenSource()
            val location = suspendCancellableCoroutine<android.location.Location?> { continuation ->
                fusedClient.getCurrentLocation(request, token.token)
                    .addOnSuccessListener { if (continuation.isActive) continuation.resume(it) }
                    .addOnFailureListener { if (continuation.isActive) continuation.resume(null) }
                continuation.invokeOnCancellation { token.cancel() }
            } ?: return LocationLookup.Unavailable
            val area = reverseGeocodeArea(location.latitude, location.longitude)
            val nearest = SudanCities.nearestCity(location.latitude, location.longitude).copy(
                isDeviceLocation = true,
                deviceAreaLabel = area
            )
            LocationLookup.Success(DeviceLocationResult(nearest, location.latitude, location.longitude, area))
        } catch (error: Exception) {
            LocationLookup.Failed(error.message ?: "تعذّر الوصول إلى الموقع.")
        }
    }

    private suspend fun reverseGeocodeArea(latitude: Double, longitude: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(appContext, Locale("ar"))
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                try {
                    geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (continuation.isActive) continuation.resume(addresses.firstOrNull()?.toArabicAreaLabel())
                        }
                        override fun onError(errorMessage: String?) {
                            if (continuation.isActive) continuation.resume(null)
                        }
                    })
                } catch (_: Exception) {
                    if (continuation.isActive) continuation.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()?.toArabicAreaLabel()
                } catch (_: Exception) { null }
            }
        }
    }

    private fun Address.toArabicAreaLabel(): String? {
        val neighborhood = subLocality?.trim()?.takeIf { it.isNotEmpty() }
        val localityName = locality?.trim()?.takeIf { it.isNotEmpty() }
        val subDistrict = subAdminArea?.trim()?.takeIf { it.isNotEmpty() }
        val stateName = adminArea?.trim()?.takeIf { it.isNotEmpty() }
        val primary = neighborhood ?: localityName ?: subDistrict ?: stateName
            ?: featureName?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val secondary = when {
            neighborhood != null && localityName != null -> localityName
            primary != stateName && stateName != null -> stateName
            else -> null
        }
        return listOfNotNull(primary, secondary).distinct().joinToString("، ")
    }
}
