package com.interlinksudan.thbat2027.data.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.notifications.PrayerNotificationRepository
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
    fun persistDocumentPermission(uri: String): Boolean
}

class SettingsRepository(context: Context) : SettingsDataSource {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)
    private val prayerNotifications = PrayerNotificationRepository(appContext)

    override fun load(): SettingsSnapshot = SettingsSnapshot(
        city = prayerNotifications.selectedCity(),
        dark = preferences.getBoolean("dark_mode", true),
        fontName = preferences.getString("app_font", "kufi") ?: "kufi",
        fontScale = preferences.getFloat("app_font_scale", 1.0f).coerceIn(0.8f, 1.4f),
        statusNotificationsEnabled = prayerNotifications.isStatusEnabled(),
        prayerModes = listOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA")
            .associateWith { prayerNotifications.prayerAlertMode(it) },
        adhanAudioUri = prayerNotifications.adhanAudioUri(),
        adhanScreenMediaUri = prayerNotifications.adhanScreenMediaUri(),
        adhanScreenMediaType = prayerNotifications.adhanScreenMediaType()
    )

    override fun saveCity(city: City) {
        prayerNotifications.saveCity(city)
    }

    override fun saveDeviceLocation(city: City, latitude: Double, longitude: Double): City {
        return prayerNotifications.saveDeviceLocation(city, latitude, longitude)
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
        prayerNotifications.setStatusEnabled(enabled, city)
    }

    override fun savePrayerMode(prayerName: String, mode: PrayerAlertMode, city: City) {
        prayerNotifications.setPrayerAlertMode(prayerName, mode, city)
    }

    override fun saveAdhanAudioUri(uri: String?) {
        if (uri == null) prayerNotifications.clearAdhanAudioUri()
        else prayerNotifications.setAdhanAudioUri(uri)
    }

    override fun saveAdhanScreenMedia(uri: String?, type: String?) {
        if (uri == null || type == null) prayerNotifications.clearAdhanScreenMedia()
        else prayerNotifications.setAdhanScreenMedia(uri, type)
    }

    override fun persistDocumentPermission(uri: String): Boolean = runCatching {
        appContext.contentResolver.takePersistableUriPermission(
            Uri.parse(uri), Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }.isSuccess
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
