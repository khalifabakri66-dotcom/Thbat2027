package com.interlinksudan.thbat2027.data.settings

import android.content.Context
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.notifications.PrayerAlerts
import com.interlinksudan.thbat2027.notifications.PrayerAlerts.PrayerAlertMode

/**
 * مصدر موحد للإعدادات الدائمة. لا تستدعيه الواجهات مباشرة.
 * تبقى تفاصيل التخزين وخدمات التنبيه هنا بدلاً من Activity/Composable.
 */
interface SettingsDataSource {
    fun load(): SettingsSnapshot
    fun saveCity(city: City)
    fun saveDeviceLocation(city: City, latitude: Double, longitude: Double): City
    fun saveDark(enabled: Boolean)
    fun saveFont(name: String)
    fun saveFontScale(scale: Float)
    fun saveStatusNotifications(enabled: Boolean, city: City)
    fun savePrayerMode(prayerName: String, mode: PrayerAlertMode, city: City)
    fun saveAdhanAudioUri(uri: String?)
    fun saveAdhanScreenMedia(uri: String?, type: String?)
    fun isFirstRunLocationProcessed(): Boolean
    fun isFirstRunLocationPrompted(): Boolean
    fun markFirstRunLocationProcessed()
    fun markFirstRunLocationPrompted()
    fun isFirstRunNotificationsPrompted(): Boolean
    fun markFirstRunNotificationsPrompted()
}

class SettingsRepository(context: Context) : SettingsDataSource {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)

    override fun load(): SettingsSnapshot = SettingsSnapshot(
        city = PrayerAlerts.selectedCity(appContext),
        dark = preferences.getBoolean("dark_mode", true),
        fontName = preferences.getString("app_font", "kufi") ?: "kufi",
        fontScale = preferences.getFloat("app_font_scale", 1.0f).coerceIn(0.8f, 1.4f),
        statusNotificationsEnabled = PrayerAlerts.isStatusEnabled(appContext),
        prayerModes = listOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA")
            .associateWith { PrayerAlerts.prayerAlertMode(appContext, it) },
        adhanAudioUri = PrayerAlerts.adhanAudioUri(appContext),
        adhanScreenMediaUri = PrayerAlerts.adhanScreenMediaUri(appContext),
        adhanScreenMediaType = PrayerAlerts.adhanScreenMediaType(appContext)
    )

    override fun saveCity(city: City) {
        PrayerAlerts.saveCity(appContext, city)
        PrayerAlerts.configure(appContext, city)
    }

    override fun saveDeviceLocation(city: City, latitude: Double, longitude: Double): City {
        PrayerAlerts.saveDeviceLocation(appContext, city, latitude, longitude)
        PrayerAlerts.configure(appContext, city)
        return PrayerAlerts.selectedCity(appContext)
    }

    override fun saveDark(enabled: Boolean) {
        preferences.edit().putBoolean("dark_mode", enabled).apply()
    }

    override fun saveFont(name: String) {
        preferences.edit().putString("app_font", name).apply()
    }

    override fun saveFontScale(scale: Float) {
        preferences.edit().putFloat("app_font_scale", scale.coerceIn(0.8f, 1.4f)).apply()
    }

    override fun saveStatusNotifications(enabled: Boolean, city: City) {
        PrayerAlerts.setStatusEnabled(appContext, enabled)
        PrayerAlerts.configure(appContext, city)
    }

    override fun savePrayerMode(prayerName: String, mode: PrayerAlertMode, city: City) {
        PrayerAlerts.setPrayerAlertMode(appContext, prayerName, mode)
        PrayerAlerts.configure(appContext, city)
    }

    override fun saveAdhanAudioUri(uri: String?) {
        if (uri == null) PrayerAlerts.clearAdhanAudioUri(appContext)
        else PrayerAlerts.setAdhanAudioUri(appContext, uri)
    }

    override fun saveAdhanScreenMedia(uri: String?, type: String?) {
        if (uri == null || type == null) PrayerAlerts.clearAdhanScreenMedia(appContext)
        else PrayerAlerts.setAdhanScreenMedia(appContext, uri, type)
    }

    override fun isFirstRunLocationProcessed() = preferences.getBoolean("first_run_location_processed", false)
    override fun isFirstRunLocationPrompted() = preferences.getBoolean("first_run_location_prompted", false)
    override fun markFirstRunLocationProcessed() {
        preferences.edit().putBoolean("first_run_location_processed", true).apply()
    }
    override fun markFirstRunLocationPrompted() {
        preferences.edit().putBoolean("first_run_location_prompted", true).apply()
    }
    override fun isFirstRunNotificationsPrompted() = preferences.getBoolean("first_run_notifications_prompted", false)
    override fun markFirstRunNotificationsPrompted() {
        preferences.edit().putBoolean("first_run_notifications_prompted", true).apply()
    }
}

data class SettingsSnapshot(
    val city: City,
    val dark: Boolean,
    val fontName: String,
    val fontScale: Float,
    val statusNotificationsEnabled: Boolean,
    val prayerModes: Map<String, PrayerAlertMode>,
    val adhanAudioUri: String?,
    val adhanScreenMediaUri: String?,
    val adhanScreenMediaType: String?
)
