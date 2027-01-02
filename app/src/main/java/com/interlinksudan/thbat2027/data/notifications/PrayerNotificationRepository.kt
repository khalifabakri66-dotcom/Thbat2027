package com.interlinksudan.thbat2027.data.notifications

import android.content.Context
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.notifications.PrayerAlerts

/** Boundary between app settings and Android prayer notification/alarm services. */
class PrayerNotificationRepository(context: Context) {
    private val appContext = context.applicationContext

    fun selectedCity(): City = PrayerAlerts.selectedCity(appContext)
    fun saveCity(city: City) {
        PrayerAlerts.saveCity(appContext, city)
        configure(city)
    }
    fun saveDeviceLocation(city: City, latitude: Double, longitude: Double): City {
        PrayerAlerts.saveDeviceLocation(appContext, city, latitude, longitude)
        configure(city)
        return selectedCity()
    }
    fun isStatusEnabled(): Boolean = PrayerAlerts.isStatusEnabled(appContext)
    fun setStatusEnabled(enabled: Boolean, city: City) {
        PrayerAlerts.setStatusEnabled(appContext, enabled)
        configure(city)
    }
    fun prayerAlertMode(prayerName: String) = PrayerAlerts.prayerAlertMode(appContext, prayerName)
    fun setPrayerAlertMode(prayerName: String, mode: PrayerAlerts.PrayerAlertMode, city: City) {
        PrayerAlerts.setPrayerAlertMode(appContext, prayerName, mode)
        configure(city)
    }
    fun adhanAudioUri(): String? = PrayerAlerts.adhanAudioUri(appContext)
    fun setAdhanAudioUri(uri: String) = PrayerAlerts.setAdhanAudioUri(appContext, uri)
    fun clearAdhanAudioUri() = PrayerAlerts.clearAdhanAudioUri(appContext)
    fun adhanScreenMediaUri(): String? = PrayerAlerts.adhanScreenMediaUri(appContext)
    fun adhanScreenMediaType(): String? = PrayerAlerts.adhanScreenMediaType(appContext)
    fun setAdhanScreenMedia(uri: String, type: String) = PrayerAlerts.setAdhanScreenMedia(appContext, uri, type)
    fun clearAdhanScreenMedia() = PrayerAlerts.clearAdhanScreenMedia(appContext)
    fun configure(city: City) = PrayerAlerts.configure(appContext, city)
}
