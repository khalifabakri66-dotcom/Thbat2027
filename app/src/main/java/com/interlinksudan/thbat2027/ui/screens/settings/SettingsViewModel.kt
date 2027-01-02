package com.interlinksudan.thbat2027.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.location.DeviceLocationRepository
import com.interlinksudan.thbat2027.data.location.DeviceLocationResult
import com.interlinksudan.thbat2027.data.settings.SettingsRepository
import com.interlinksudan.thbat2027.data.settings.SettingsDataSource
import com.interlinksudan.thbat2027.data.settings.SettingsSnapshot
import com.interlinksudan.thbat2027.notifications.PrayerAlerts.PrayerAlertMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * يحتفظ بحالة الإعدادات ويعالج أحداث المستخدم.
 * لا يحتوي على Activity أو عناصر Compose.
 */
class SettingsViewModel(
    private val repository: SettingsDataSource,
    private val locationRepository: DeviceLocationRepository
) : ViewModel() {
    private val _state = MutableStateFlow(repository.load())
    val state: StateFlow<SettingsSnapshot> = _state.asStateFlow()

    fun selectCity(city: City) {
        repository.saveCity(city)
        _state.update { it.copy(city = city) }
    }

    fun isLocationEnabled(): Boolean = locationRepository.isLocationEnabled()

    suspend fun resolveDeviceLocation(hasFineLocation: Boolean): DeviceLocationResult? =
        locationRepository.resolveCurrentLocation(hasFineLocation)

    fun setDeviceLocation(city: City, latitude: Double, longitude: Double) {
        val savedCity = repository.saveDeviceLocation(city, latitude, longitude)
        _state.update { it.copy(city = savedCity) }
    }

    fun setDark(enabled: Boolean) {
        repository.saveDark(enabled)
        _state.update { it.copy(dark = enabled) }
    }

    fun setFont(name: String) {
        repository.saveFont(name)
        _state.update { it.copy(fontName = name) }
    }

    fun setFontScale(scale: Float) {
        val normalized = scale.coerceIn(0.8f, 1.4f)
        repository.saveFontScale(normalized)
        _state.update { it.copy(fontScale = normalized) }
    }

    fun setStatusNotifications(enabled: Boolean) {
        val currentCity = _state.value.city
        repository.saveStatusNotifications(enabled, currentCity)
        _state.update { it.copy(statusNotificationsEnabled = enabled) }
    }

    fun setPrayerMode(prayerName: String, mode: PrayerAlertMode) {
        repository.savePrayerMode(prayerName, mode, _state.value.city)
        _state.update { it.copy(prayerModes = it.prayerModes + (prayerName to mode)) }
    }

    fun setAdhanAudioUri(uri: String?) {
        repository.saveAdhanAudioUri(uri)
        _state.update { it.copy(adhanAudioUri = uri) }
    }

    fun setAdhanScreenMedia(uri: String?, type: String?) {
        repository.saveAdhanScreenMedia(uri, type)
        _state.update { it.copy(adhanScreenMediaUri = uri, adhanScreenMediaType = type) }
    }

    fun refreshStatusNotifications() {
        _state.update { it.copy(statusNotificationsEnabled = repository.load().statusNotificationsEnabled) }
    }
}

class SettingsViewModelFactory(
    private val applicationContext: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return SettingsViewModel(SettingsRepository(applicationContext), DeviceLocationRepository(applicationContext)) as T
    }
}
