package com.interlinksudan.thbat2027.notifications

import android.content.Context
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.SudanCities

/** Persistence and migration for prayer/location alert preferences. */
internal object PrayerAlertPreferences {
    private const val PREFS = "thbat_preferences"
    private const val LOCATION_PREFS = "thbat_device_location"
    private const val KEY_CITY = "city_name"
    private const val KEY_STATE = "state_name"
    private const val KEY_LEGACY_ENABLED = "prayer_alerts_enabled"
    private const val KEY_STATUS_ENABLED = "status_notification_enabled"
    private const val KEY_ADHAN_ENABLED = "adhan_sound_enabled"
    private const val KEY_ADHAN_SCREEN_MEDIA_TYPE = "adhan_screen_media_type"
    private const val KEY_PRAYER_SCREEN_PREFIX = "adhan_screen_enabled_"
    private const val KEY_PRAYER_ADHAN_PREFIX = "adhan_sound_enabled_"
    private const val KEY_PRAYER_ALERT_MODE_PREFIX = "prayer_alert_mode_"
    private const val KEY_PRAYER_ALERT_MODE_MIGRATED = "prayer_alert_mode_migrated_v1"
    private const val KEY_DEVICE_LOCATION = "device_location_enabled"
    private const val KEY_LATITUDE = "device_location_latitude"
    private const val KEY_LONGITUDE = "device_location_longitude"
    private const val KEY_DEVICE_AREA_LABEL = "device_location_area_label"
    private val screenPrayerNames = listOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA")

        /**
         * Keep precise device coordinates in a dedicated preferences file so Android
         * Auto Backup and device-to-device transfer can exclude them without losing
         * the user's ordinary app settings.
         */
        private fun deviceLocationPreferences(context: Context) =
            context.getSharedPreferences(LOCATION_PREFS, Context.MODE_PRIVATE)
    
        private fun migrateDeviceLocationPreferences(context: Context) {
            val appPrefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (!appPrefs.contains(KEY_DEVICE_LOCATION)) return
            val locationPrefs = deviceLocationPreferences(context)
            if (!locationPrefs.contains(KEY_DEVICE_LOCATION)) {
                locationPrefs.edit()
                    .putBoolean(KEY_DEVICE_LOCATION, appPrefs.getBoolean(KEY_DEVICE_LOCATION, false))
                    .putString(KEY_LATITUDE, appPrefs.getString(KEY_LATITUDE, null))
                    .putString(KEY_LONGITUDE, appPrefs.getString(KEY_LONGITUDE, null))
                    .putString(KEY_DEVICE_AREA_LABEL, appPrefs.getString(KEY_DEVICE_AREA_LABEL, null))
                    .apply()
            }
            appPrefs.edit()
                .remove(KEY_DEVICE_LOCATION).remove(KEY_LATITUDE).remove(KEY_LONGITUDE)
                .remove(KEY_DEVICE_AREA_LABEL).apply()
        }
    
        fun saveCity(context: Context, city: City) {
            migrateDeviceLocationPreferences(context)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_CITY, city.name).putString(KEY_STATE, city.state).apply()
            deviceLocationPreferences(context).edit().clear().putBoolean(KEY_DEVICE_LOCATION, false).apply()
        }
    
        fun saveDeviceLocation(context: Context, nearestCity: City, latitude: Double, longitude: Double) {
            migrateDeviceLocationPreferences(context)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_CITY, nearestCity.name).putString(KEY_STATE, nearestCity.state).apply()
            deviceLocationPreferences(context).edit()
                .putBoolean(KEY_DEVICE_LOCATION, true)
                .putString(KEY_LATITUDE, latitude.toString()).putString(KEY_LONGITUDE, longitude.toString())
                .putString(KEY_DEVICE_AREA_LABEL, nearestCity.deviceAreaLabel).apply()
        }
    
        fun selectedCity(context: Context): City {
            migrateDeviceLocationPreferences(context)
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val locationPrefs = deviceLocationPreferences(context)
            val name = prefs.getString(KEY_CITY, null)
            val state = prefs.getString(KEY_STATE, null)
            val areaLabel = locationPrefs.getString(KEY_DEVICE_AREA_LABEL, null)
            val nearest = SudanCities.cities.firstOrNull { it.name == name && it.state == state } ?: SudanCities.default
            if (!locationPrefs.getBoolean(KEY_DEVICE_LOCATION, false)) return nearest
            val latitude = locationPrefs.getString(KEY_LATITUDE, null)?.toDoubleOrNull()
            val longitude = locationPrefs.getString(KEY_LONGITUDE, null)?.toDoubleOrNull()
            if (latitude == null || longitude == null || latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return nearest
            if (name == "موقعك الحالي") {
                return City("موقعك الحالي", "", latitude, longitude, isDeviceLocation = true, deviceAreaLabel = areaLabel)
            }
            return nearest.copy(latitude = latitude, longitude = longitude, isDeviceLocation = true, deviceAreaLabel = areaLabel)
        }
    
        // Migrate the old combined switch once, preserving the user's previous behaviour.
        internal fun migrateLegacySettings(context: Context) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (!prefs.contains(KEY_STATUS_ENABLED) || !prefs.contains(KEY_ADHAN_ENABLED)) {
                val legacyValue = prefs.getBoolean(KEY_LEGACY_ENABLED, false)
                prefs.edit()
                    .putBoolean(KEY_STATUS_ENABLED, prefs.getBoolean(KEY_STATUS_ENABLED, legacyValue))
                    .putBoolean(KEY_ADHAN_ENABLED, prefs.getBoolean(KEY_ADHAN_ENABLED, legacyValue))
                    .apply()
            }
        }
    
        fun isStatusEnabled(context: Context): Boolean {
            migrateLegacySettings(context)
            return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_STATUS_ENABLED, false)
        }
    
        fun isAdhanEnabled(context: Context): Boolean {
            migrateLegacySettings(context)
            return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ADHAN_ENABLED, false)
        }
    
        fun setStatusEnabled(context: Context, enabled: Boolean) {
            migrateLegacySettings(context)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_STATUS_ENABLED, enabled).apply()
        }
    
        fun setAdhanEnabled(context: Context, enabled: Boolean) {
            migrateLegacySettings(context)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ADHAN_ENABLED, enabled).apply()
        }
    
        fun prayerAlertMode(context: Context, prayerName: String): PrayerAlerts.PrayerAlertMode {
            if (prayerName !in screenPrayerNames) return PrayerAlerts.PrayerAlertMode.OFF
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return PrayerAlerts.PrayerAlertMode.fromStoredValue(
                prefs.getString(KEY_PRAYER_ALERT_MODE_PREFIX + prayerName, PrayerAlerts.PrayerAlertMode.SOUND.name)
            )
        }
    
        fun isPrayerScreenEnabled(context: Context, prayerName: String): Boolean =
            prayerAlertMode(context, prayerName) == PrayerAlerts.PrayerAlertMode.VIDEO
    
        fun isPrayerVideoEnabled(context: Context, prayerName: String): Boolean =
            prayerAlertMode(context, prayerName) == PrayerAlerts.PrayerAlertMode.VIDEO
    
fun isPrayerAdhanEnabled(context: Context, prayerName: String): Boolean =
            prayerAlertMode(context, prayerName) == PrayerAlerts.PrayerAlertMode.SOUND
    
        fun isPrayerFeatureEnabled(context: Context, prayerName: String): Boolean =
            prayerAlertMode(context, prayerName) != PrayerAlerts.PrayerAlertMode.OFF
    
        fun setPrayerAlertMode(context: Context, prayerName: String, mode: PrayerAlerts.PrayerAlertMode) {
            if (prayerName !in screenPrayerNames) return
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_PRAYER_ALERT_MODE_PREFIX + prayerName, mode.name)
                // Keep legacy flags synchronized for safe downgrade compatibility.
                .putBoolean(KEY_PRAYER_SCREEN_PREFIX + prayerName, mode.hasScreen)
                .putBoolean(KEY_PRAYER_ADHAN_PREFIX + prayerName, mode.hasSound)
                .apply()
        }
    
        internal fun migratePrayerAlertModes(context: Context) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (prefs.getBoolean(KEY_PRAYER_ALERT_MODE_MIGRATED, false)) return
            val globalSoundWasEnabled = prefs.getBoolean(KEY_ADHAN_ENABLED, false)
            val edit = prefs.edit()
            screenPrayerNames.forEach { prayerName ->
                val screen = prefs.getBoolean(KEY_PRAYER_SCREEN_PREFIX + prayerName, false)
                val sound = prefs.getBoolean(KEY_PRAYER_ADHAN_PREFIX + prayerName, false) || globalSoundWasEnabled
                val mode = when {
                    screen -> PrayerAlerts.PrayerAlertMode.VIDEO
                    sound -> PrayerAlerts.PrayerAlertMode.SOUND
                    else -> PrayerAlerts.PrayerAlertMode.SOUND
                }
                edit.putString(KEY_PRAYER_ALERT_MODE_PREFIX + prayerName, mode.name)
            }
            edit.putBoolean(KEY_PRAYER_ALERT_MODE_MIGRATED, true)
            if (globalSoundWasEnabled) edit.putBoolean(KEY_ADHAN_ENABLED, false)
            edit.apply()
        }
    
        fun isAnyPrayerScreenEnabled(context: Context): Boolean =
            screenPrayerNames.any { isPrayerScreenEnabled(context, it) }
    
        fun isAnyPrayerAdhanEnabled(context: Context): Boolean =
            screenPrayerNames.any { isPrayerAdhanEnabled(context, it) }
    
        fun isAnyPrayerDefaultVideoAudioEnabled(context: Context): Boolean {
            val hasCustomVideo = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_ADHAN_SCREEN_MEDIA_TYPE, null) == "video"
            return !hasCustomVideo && screenPrayerNames.any { isPrayerVideoEnabled(context, it) }
        }
}
