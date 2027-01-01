package com.interlinksudan.thbat2027.data.settings

import android.content.Context
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.notifications.PrayerAlerts

/**
 * مصدر موحد للإعدادات الدائمة. لا تستدعيه الواجهات مباشرة.
 * تبقى تفاصيل التخزين وخدمات التنبيه هنا بدلاً من Activity/Composable.
 */
interface SettingsDataSource {
    override fun load(): SettingsSnapshot
    override fun saveCity(city: City)
    override fun saveDeviceLocation(city: City, latitude: Double, longitude: Double): City
    override fun saveDark(enabled: Boolean)
    override fun saveFont(name: String)
    override fun saveFontScale(scale: Float)
    override fun saveStatusNotifications(enabled: Boolean, city: City)
}

class SettingsRepository(context: Context) : SettingsDataSource {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)

    fun load(): SettingsSnapshot = SettingsSnapshot(
        city = PrayerAlerts.selectedCity(appContext),
        dark = preferences.getBoolean("dark_mode", true),
        fontName = preferences.getString("app_font", "kufi") ?: "kufi",
        fontScale = preferences.getFloat("app_font_scale", 1.0f).coerceIn(0.8f, 1.4f),
        statusNotificationsEnabled = PrayerAlerts.isStatusEnabled(appContext)
    )

    fun saveCity(city: City) {
        PrayerAlerts.saveCity(appContext, city)
        PrayerAlerts.configure(appContext, city)
    }

    fun saveDeviceLocation(city: City, latitude: Double, longitude: Double): City {
        PrayerAlerts.saveDeviceLocation(appContext, city, latitude, longitude)
        return PrayerAlerts.selectedCity(appContext)
    }

    fun saveDark(enabled: Boolean) {
        preferences.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun saveFont(name: String) {
        preferences.edit().putString("app_font", name).apply()
    }

    fun saveFontScale(scale: Float) {
        preferences.edit().putFloat("app_font_scale", scale.coerceIn(0.8f, 1.4f)).apply()
    }

    fun saveStatusNotifications(enabled: Boolean, city: City) {
        PrayerAlerts.setStatusEnabled(appContext, enabled)
        PrayerAlerts.configure(appContext, city)
    }
}

data class SettingsSnapshot(
    val city: City,
    val dark: Boolean,
    val fontName: String,
    val fontScale: Float,
    val statusNotificationsEnabled: Boolean
)
