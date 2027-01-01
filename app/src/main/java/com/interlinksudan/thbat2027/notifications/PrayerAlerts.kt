package com.interlinksudan.thbat2027.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.widget.RemoteViews
import android.view.View
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.interlinksudan.thbat2027.MainActivity
import com.interlinksudan.thbat2027.R
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.SudanCities
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import com.interlinksudan.thbat2027.weather.WeatherRepository
import com.batoulapps.adhan.Prayer
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle
import java.util.Locale
import java.util.Date

object PrayerAlerts {
    enum class PrayerAlertMode {
        OFF, SOUND, VIDEO, SCREEN, FULL;

        val hasSound: Boolean get() = this == SOUND || this == FULL
        val hasScreen: Boolean get() = this == VIDEO || this == SCREEN || this == FULL

        companion object {
            fun fromStoredValue(value: String?): PrayerAlertMode = when (value) {
                "SOUND" -> SOUND
                "VIDEO", "SCREEN", "FULL" -> VIDEO
                else -> OFF
            }
        }
    }

    private const val PREFS = "thbat_preferences"
    private const val LOCATION_PREFS = "thbat_device_location"
    private const val KEY_CITY = "city_name"
    private const val KEY_STATE = "state_name"
    private const val KEY_LEGACY_ENABLED = "prayer_alerts_enabled"
    private const val KEY_STATUS_ENABLED = "status_notification_enabled"
    private const val KEY_ADHAN_ENABLED = "adhan_sound_enabled"
    private const val KEY_PRAYER_SCREEN_PREFIX = "adhan_screen_enabled_"
    private const val KEY_PRAYER_ADHAN_PREFIX = "adhan_sound_enabled_"
    private const val KEY_PRAYER_ADHAN_MIGRATED = "per_prayer_adhan_migrated"
    private const val KEY_PRAYER_ALERT_MODE_PREFIX = "prayer_alert_mode_"
    private const val KEY_PRAYER_ALERT_MODE_MIGRATED = "prayer_alert_mode_migrated_v1"
    private const val KEY_ADHAN_AUDIO_URI = "adhan_audio_uri"
    private const val KEY_ADHAN_SCREEN_MEDIA_URI = "adhan_screen_media_uri"
    private const val KEY_ADHAN_SCREEN_MEDIA_TYPE = "adhan_screen_media_type"
    private const val KEY_DEVICE_LOCATION = "device_location_enabled"
    private const val KEY_LATITUDE = "device_location_latitude"
    private const val KEY_LONGITUDE = "device_location_longitude"
    private const val KEY_DEVICE_AREA_LABEL = "device_location_area_label"
    const val STATUS_CHANNEL = "thbat_prayer_status_v4"
    const val PLAYBACK_CHANNEL = "thbat_adhan_playback_v1"
    const val ADHAN_FALLBACK_CHANNEL = "thbat_adhan_fallback_v1"
    const val SCREEN_CHANNEL = "thbat_adhan_screen_v2"
    const val STATUS_ID = 7001
    const val PLAYBACK_ID = 7002
    const val SCREEN_ID = 7003
    const val ACTION_REFRESH = "com.interlinksudan.thbat2027.REFRESH_STATUS"

    private fun selectedFontKey(context: Context): String =
        when (context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("app_font", "kufi")) {
            "amiri", "naskh" -> "amiri"
            "katibeh" -> "katibeh"
            else -> "kufi"
        }

    private fun compactStatusLayout(context: Context): Int = when (selectedFontKey(context)) {
        "amiri" -> R.layout.notification_prayer_status_compact_amiri
        "katibeh" -> R.layout.notification_prayer_status_compact_katibeh
        else -> R.layout.notification_prayer_status_compact
    }

    private fun expandedStatusLayout(context: Context): Int = when (selectedFontKey(context)) {
        "amiri" -> R.layout.notification_prayer_status_expanded_amiri
        "katibeh" -> R.layout.notification_prayer_status_expanded_katibeh
        else -> R.layout.notification_prayer_status_expanded
    }

    private fun messageLayout(context: Context): Int = when (selectedFontKey(context)) {
        "amiri" -> R.layout.notification_message_amiri
        "katibeh" -> R.layout.notification_message_katibeh
        else -> R.layout.notification_message_kufi
    }

    fun messageViews(
        context: Context,
        title: String,
        message: String,
        actionLabel: String? = null,
        actionIntent: PendingIntent? = null
    ): RemoteViews = RemoteViews(context.packageName, messageLayout(context)).apply {
        setTextViewText(R.id.notification_message_title, title)
        setTextViewText(R.id.notification_message_text, message)
        if (actionLabel != null && actionIntent != null) {
            setTextViewText(R.id.notification_message_action, actionLabel)
            setOnClickPendingIntent(R.id.notification_message_action, actionIntent)
            setViewVisibility(R.id.notification_message_action, View.VISIBLE)
        } else {
            setViewVisibility(R.id.notification_message_action, View.GONE)
        }
    }
    private const val NEXT_ALARM_REQUEST = 7010
    private const val REFRESH_REQUEST = 7011
    const val EXTRA_PRAYER_NAME = "com.interlinksudan.thbat2027.PRAYER_NAME"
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
    private fun migrateLegacySettings(context: Context) {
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

    fun prayerAlertMode(context: Context, prayerName: String): PrayerAlertMode {
        if (prayerName !in screenPrayerNames) return PrayerAlertMode.OFF
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return PrayerAlertMode.fromStoredValue(
            prefs.getString(KEY_PRAYER_ALERT_MODE_PREFIX + prayerName, PrayerAlertMode.SOUND.name)
        )
    }

    fun isPrayerScreenEnabled(context: Context, prayerName: String): Boolean =
        prayerAlertMode(context, prayerName) == PrayerAlertMode.VIDEO

    fun isPrayerVideoEnabled(context: Context, prayerName: String): Boolean =
        prayerAlertMode(context, prayerName) == PrayerAlertMode.VIDEO

    fun shouldPlayDefaultVideoAudio(context: Context, prayerName: String?): Boolean =
        prayerName != null && isPrayerVideoEnabled(context, prayerName) &&
            adhanScreenMediaType(context) != "video"

    fun isPrayerAdhanEnabled(context: Context, prayerName: String): Boolean =
        prayerAlertMode(context, prayerName) == PrayerAlertMode.SOUND

    fun isPrayerFeatureEnabled(context: Context, prayerName: String): Boolean =
        prayerAlertMode(context, prayerName) != PrayerAlertMode.OFF

    fun setPrayerAlertMode(context: Context, prayerName: String, mode: PrayerAlertMode) {
        if (prayerName !in screenPrayerNames) return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_PRAYER_ALERT_MODE_PREFIX + prayerName, mode.name)
            // Keep legacy flags synchronized for safe downgrade compatibility.
            .putBoolean(KEY_PRAYER_SCREEN_PREFIX + prayerName, mode.hasScreen)
            .putBoolean(KEY_PRAYER_ADHAN_PREFIX + prayerName, mode.hasSound)
            .apply()
    }

    private fun migratePrayerAlertModes(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_PRAYER_ALERT_MODE_MIGRATED, false)) return
        val globalSoundWasEnabled = prefs.getBoolean(KEY_ADHAN_ENABLED, false)
        val edit = prefs.edit()
        screenPrayerNames.forEach { prayerName ->
            val screen = prefs.getBoolean(KEY_PRAYER_SCREEN_PREFIX + prayerName, false)
            val sound = prefs.getBoolean(KEY_PRAYER_ADHAN_PREFIX + prayerName, false) || globalSoundWasEnabled
            val mode = when {
                screen -> PrayerAlertMode.VIDEO
                sound -> PrayerAlertMode.SOUND
                else -> PrayerAlertMode.SOUND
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

    fun isAnyPrayerDefaultVideoAudioEnabled(context: Context): Boolean =
        screenPrayerNames.any { shouldPlayDefaultVideoAudio(context, it) }

    fun showPrayerScreenAlert(context: Context, prayerName: String, prayerLabel: String) {
        if (!isPrayerScreenEnabled(context, prayerName)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return
        createChannels(context)
        val requestCode = SCREEN_ID + prayerName.hashCode().and(0x0fff)
        val openScreen = Intent(context, MainActivity::class.java).apply {
            setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(MainActivity.EXTRA_OPEN_ADHAN_SCREEN, true)
        }
        val screenIntent = PendingIntent.getActivity(
            context, requestCode, openScreen,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificationBuilder = NotificationCompat.Builder(context, SCREEN_CHANNEL)
            .setSmallIcon(R.drawable.ic_status_thbat)
            .setCustomContentView(messageViews(context, "حان وقت صلاة $prayerLabel", "شاشة الأذان"))
            .setCustomBigContentView(messageViews(context, "حان وقت صلاة $prayerLabel", "شاشة الأذان"))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(screenIntent)
            .setAutoCancel(true)
            .setTimeoutAfter(60_000L)
            .setOngoing(false)

        // Android 14+ gates full-screen intents behind special app access.
        // Keep a high-priority heads-up notification as the graceful fallback.
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT < 34 || notificationManager.canUseFullScreenIntent()) {
            notificationBuilder.setFullScreenIntent(screenIntent, true)
        }
        NotificationManagerCompat.from(context).notify(requestCode, notificationBuilder.build())
    }

    fun showApproximateAdhanFallback(context: Context, prayerLabel: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return
        createChannels(context)
        val openApp = Intent(context, MainActivity::class.java).apply {
            setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val contentIntent = PendingIntent.getActivity(
            context, STATUS_ID + prayerLabel.hashCode().and(0x0fff), openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, ADHAN_FALLBACK_CHANNEL)
            .setSmallIcon(R.drawable.ic_status_thbat)
            .setCustomContentView(messageViews(context, "حان وقت صلاة $prayerLabel", "تعذّر تشغيل ملف الأذان في الخلفية. اسمح بالتنبيهات الدقيقة لتشغيله في موعده."))
            .setCustomBigContentView(messageViews(context, "حان وقت صلاة $prayerLabel", "تعذّر تشغيل ملف الأذان في الخلفية. اسمح بالتنبيهات الدقيقة لتشغيله في موعده."))
            .setContentIntent(contentIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setTimeoutAfter(120_000L)
            .build()
        NotificationManagerCompat.from(context).notify(7100 + prayerLabel.hashCode().and(0x0fff), notification)
    }

    fun adhanAudioUri(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ADHAN_AUDIO_URI, null)

    private fun releasePersistedReadPermission(context: Context, uriString: String?) {
        if (uriString.isNullOrBlank()) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // A single persisted grant may be referenced by both the audio and screen-media settings.
        if (prefs.getString(KEY_ADHAN_AUDIO_URI, null) == uriString ||
            prefs.getString(KEY_ADHAN_SCREEN_MEDIA_URI, null) == uriString
        ) return
        runCatching {
            context.contentResolver.releasePersistableUriPermission(
                Uri.parse(uriString), Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    fun setAdhanAudioUri(context: Context, uri: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val previous = prefs.getString(KEY_ADHAN_AUDIO_URI, null)
        prefs.edit().putString(KEY_ADHAN_AUDIO_URI, uri).apply()
        if (previous != uri) releasePersistedReadPermission(context, previous)
    }

    fun clearAdhanAudioUri(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val previous = prefs.getString(KEY_ADHAN_AUDIO_URI, null)
        prefs.edit().remove(KEY_ADHAN_AUDIO_URI).apply()
        releasePersistedReadPermission(context, previous)
    }

    fun adhanScreenMediaUri(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ADHAN_SCREEN_MEDIA_URI, null)

    fun adhanScreenMediaType(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ADHAN_SCREEN_MEDIA_TYPE, null)

    fun setAdhanScreenMedia(context: Context, uri: String, type: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val previous = prefs.getString(KEY_ADHAN_SCREEN_MEDIA_URI, null)
        prefs.edit()
            .putString(KEY_ADHAN_SCREEN_MEDIA_URI, uri)
            .putString(KEY_ADHAN_SCREEN_MEDIA_TYPE, type)
            .apply()
        if (previous != uri) releasePersistedReadPermission(context, previous)
    }

    fun clearAdhanScreenMedia(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val previous = prefs.getString(KEY_ADHAN_SCREEN_MEDIA_URI, null)
        prefs.edit()
            .remove(KEY_ADHAN_SCREEN_MEDIA_URI)
            .remove(KEY_ADHAN_SCREEN_MEDIA_TYPE)
            .apply()
        releasePersistedReadPermission(context, previous)
    }

    fun previewAdhan(context: Context) {
        ContextCompat.startForegroundService(context, Intent(context, AdhanPlaybackService::class.java).setAction(AdhanPlaybackService.ACTION_PREVIEW))
    }

    fun stopAdhan(context: Context) {
        // stopService is safe from an alarm receiver and releases the active player in onDestroy().
        context.stopService(Intent(context, AdhanPlaybackService::class.java))
    }

    // Configure each feature independently; neither switch controls the other.
    fun configure(context: Context, city: City) {
        migrateLegacySettings(context)
        migratePrayerAlertModes(context)
        createChannels(context)
        // Daily Quran reminders are scheduled independently from adhan/status notifications.
        DailyVerseAlerts.schedule(context, city)
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (isStatusEnabled(context)) {
            showStatus(context, city)
            scheduleRefresh(context)
        } else {
            alarms.cancel(refreshPendingIntent(context))
            NotificationManagerCompat.from(context).cancel(STATUS_ID)
        }

        if (isAdhanEnabled(context) || isAnyPrayerAdhanEnabled(context) || isStatusEnabled(context) || isAnyPrayerScreenEnabled(context)) {
            // Keep the next-prayer alarm for enabled prayer features, even when adhan audio is off.
            scheduleNext(context, city)
        } else {
            alarms.cancel(nextPendingIntent(context, "CANCEL"))
        }
        if (!isAdhanEnabled(context) &&
            !isAnyPrayerAdhanEnabled(context) &&
            !isAnyPrayerDefaultVideoAudioEnabled(context)
        ) {
            context.stopService(Intent(context, AdhanPlaybackService::class.java))
        }
    }

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(STATUS_CHANNEL, "حالة مواقيت الصلاة", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "إشعار عادي يعرض الصلاة القادمة والعد التنازلي مع صوت التنبيه والاهتزاز الافتراضيين"
                setSound(
                    android.provider.Settings.System.DEFAULT_NOTIFICATION_URI,
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
                )
                enableVibration(true)
                setShowBadge(false)
            })
            manager.createNotificationChannel(NotificationChannel(SCREEN_CHANNEL, "شاشة الأذان", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "تنبيه بارز عند دخول وقت الصلاة لعرض شاشة الأذان دون نغمة إشعار النظام"
                setSound(null, null)
                enableVibration(true)
                setShowBadge(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            })
            manager.createNotificationChannel(NotificationChannel(PLAYBACK_CHANNEL, "صوت الأذان", NotificationManager.IMPORTANCE_LOW).apply {
                description = "إشعار تشغيل الأذان"
                setSound(null, null)
                enableVibration(false)
            })
            manager.createNotificationChannel(NotificationChannel(ADHAN_FALLBACK_CHANNEL, "تنبيه الصلاة عند تعذّر تشغيل الأذان", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "تنبيه صوتي بديل عندما يمنع النظام تشغيل خدمة الأذان من الخلفية"
                setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION).build())
                enableVibration(true)
            })
        }
    }

    fun showStatus(context: Context, city: City) {
        if (!isStatusEnabled(context)) return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        createChannels(context)
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            notificationManager.getNotificationChannel(STATUS_CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE
        ) return
        val schedule = PrayerCalculator.calculate(city, context = context)
        val next = schedule.next
        val now = System.currentTimeMillis()
        val today = LocalDate.now(ZoneId.of("Africa/Khartoum"))
        val maghribMillis = schedule.moments.first { it.prayer == Prayer.MAGHRIB }.time.time
        val shariaDate = PrayerCalculator.shariaDate(today, now, maghribMillis)
        val shariaHijri = DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ar"))
            .withDecimalStyle(DecimalStyle.STANDARD).format(HijrahDate.from(shariaDate))
        val shariaDayName = shariaDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("ar"))
        val previous = schedule.moments
            .filter { it.prayer != Prayer.SUNRISE && it.time.before(next.time) }
            .lastOrNull()?.time
        val progress = if (previous == null || next.time.time <= previous.time) 0
            else (((now - previous.time).toDouble() / (next.time.time - previous.time).toDouble()) * 100).toInt().coerceIn(0, 100)
        val openApp = Intent(context, MainActivity::class.java).apply {
            setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val contentIntent = PendingIntent.getActivity(context, STATUS_ID, openApp, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val temperatureText = WeatherRepository.cachedTemperatureC(context, city)
            ?.let { String.format(Locale.US, "%.0f°", it) } ?: "—"
        fun statusViews(layoutId: Int, expanded: Boolean): RemoteViews =
            RemoteViews(context.packageName, layoutId).apply {
                setTextViewText(R.id.status_remaining_label, "متبقي")
                setChronometer(
                    R.id.status_countdown,
                    SystemClock.elapsedRealtime() + (next.time.time - System.currentTimeMillis()).coerceAtLeast(0L),
                    null,
                    true
                )
                setChronometerCountDown(R.id.status_countdown, true)
                setProgressBar(R.id.status_progress, 100, progress, false)
                setTextViewText(R.id.status_prayer, "الصلاة القادمة: ${next.name}")
                setTextViewText(R.id.status_prayer_time, PrayerCalculator.formatTime(next.time))
                if (expanded) {
                    setTextViewText(R.id.status_day, shariaDayName)
                    setTextViewText(R.id.status_hijri, shariaHijri)
                    setTextViewText(R.id.status_temperature_label, "درجة الحرارة")
                    setTextViewText(R.id.status_temperature_value, temperatureText)
                }
            }
        val compact = statusViews(compactStatusLayout(context), expanded = false)
        val expanded = statusViews(expandedStatusLayout(context), expanded = true)
        val notification = NotificationCompat.Builder(context, STATUS_CHANNEL)
            .setSmallIcon(R.drawable.ic_status_thbat)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(compact)
            .setCustomBigContentView(expanded)
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()
        NotificationManagerCompat.from(context).notify(STATUS_ID, notification)
    }

    fun scheduleNext(context: Context, city: City) {
        val now = Date()
        val today = LocalDate.now(ZoneId.of("Africa/Khartoum"))
        val candidates = PrayerCalculator.calculateForDate(city, today, context) +
            PrayerCalculator.calculateForDate(city, today.plusDays(1), context)
        val scheduleEveryPrayer = isAdhanEnabled(context) || isStatusEnabled(context)
        val next = candidates.filter { moment ->
            moment.prayer != Prayer.SUNRISE && moment.time.after(now) &&
                (scheduleEveryPrayer || isPrayerFeatureEnabled(context, moment.prayer.name))
        }.minByOrNull { it.time.time } ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = next.time.time.coerceAtLeast(System.currentTimeMillis() + 1000)
        if (Build.VERSION.SDK_INT >= 31 && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, nextPendingIntent(context, next.prayer.name))
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, nextPendingIntent(context, next.prayer.name))
        }
    }

    private fun scheduleRefresh(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setInexactRepeating(
            AlarmManager.RTC, System.currentTimeMillis() + 15 * 60 * 1000L,
            15 * 60 * 1000L, refreshPendingIntent(context)
        )
    }

    private fun nextPendingIntent(context: Context, prayerName: String): PendingIntent =
        PendingIntent.getBroadcast(
            context, NEXT_ALARM_REQUEST,
            Intent(context, PrayerAlarmReceiver::class.java).putExtra(EXTRA_PRAYER_NAME, prayerName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun refreshPendingIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(context, REFRESH_REQUEST, Intent(context, PrayerAlarmReceiver::class.java).setAction(ACTION_REFRESH), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val city = PrayerAlerts.selectedCity(context)
        if (intent?.action == PrayerAlerts.ACTION_REFRESH) {
            if (PrayerAlerts.isStatusEnabled(context)) PrayerAlerts.showStatus(context, city)
            return
        }

        val adhanEnabled = PrayerAlerts.isAdhanEnabled(context)
        val statusEnabled = PrayerAlerts.isStatusEnabled(context)
        val prayerName = intent?.getStringExtra(PrayerAlerts.EXTRA_PRAYER_NAME)
        val prayerLabel = prayerName?.let { name ->
            PrayerCalculator.calculate(city, context = context).moments
                .firstOrNull { it.prayer.name == name }?.name ?: name
        } ?: "الصلاة"
        if (prayerName != null) {
            if (PrayerAlerts.isPrayerVideoEnabled(context, prayerName)) {
                // Prevent an earlier audio-only adhan from overlapping a video alert.
                PrayerAlerts.stopAdhan(context)
            }
            PrayerAlerts.showPrayerScreenAlert(context, prayerName, prayerLabel)
        }
        val shouldPlayAdhan = adhanEnabled ||
            (prayerName != null && PrayerAlerts.isPrayerAdhanEnabled(context, prayerName)) ||
            PrayerAlerts.shouldPlayDefaultVideoAudio(context, prayerName)
        if (shouldPlayAdhan) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            val exactAlarmAllowed = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
            if (exactAlarmAllowed) {
                val playbackIntent = Intent(context, AdhanPlaybackService::class.java)
                    .putExtra(PrayerAlerts.EXTRA_PRAYER_NAME, prayerName)
                try {
                    ContextCompat.startForegroundService(context, playbackIntent)
                } catch (_: IllegalStateException) {
                    PrayerAlerts.showApproximateAdhanFallback(context, prayerLabel)
                } catch (_: SecurityException) {
                    PrayerAlerts.showApproximateAdhanFallback(context, prayerLabel)
                }
            } else {
                // Inexact alarms cannot reliably launch a media-playback foreground service from background.
                PrayerAlerts.showApproximateAdhanFallback(context, prayerLabel)
            }
        }
        if (statusEnabled) {
            PrayerAlerts.showStatus(context, city)
        }
        // The same prayer-boundary alarm refreshes the status-only configuration too.
        if (adhanEnabled || statusEnabled ||
            PrayerAlerts.isAnyPrayerScreenEnabled(context) ||
            PrayerAlerts.isAnyPrayerAdhanEnabled(context)
        ) {
            PrayerAlerts.scheduleNext(context, city)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> {
                // Rebuild prayer alarms from the current wall clock, date and permission state.
                PrayerAlerts.configure(context, PrayerAlerts.selectedCity(context))
            }
        }
    }
}

class AdhanPlaybackService : Service() {
    private var player: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var pausedForFocus = false
    private val audioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    }
    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> stopSelf()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                player?.let { current ->
                    runCatching { if (current.isPlaying) current.pause() }
                    pausedForFocus = true
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK ->
                runCatching { player?.setVolume(0.2f, 0.2f) }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching { player?.setVolume(1f, 1f) }
                if (pausedForFocus) {
                    pausedForFocus = false
                    runCatching { player?.start() }
                }
            }
        }
    }

    private fun abandonAudioFocus() {
        audioFocusRequest?.let { request -> audioManager?.abandonAudioFocusRequest(request) }
        audioFocusRequest = null
        audioManager = null
        pausedForFocus = false
    }

    companion object {
        const val ACTION_STOP = "com.interlinksudan.thbat2027.STOP_ADHAN"
        const val ACTION_PREVIEW = "com.interlinksudan.thbat2027.PREVIEW_ADHAN"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            player?.let { current ->
                runCatching { if (current.isPlaying) current.stop() }
                runCatching { current.release() }
            }
            player = null
            abandonAudioFocus()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val isPreview = intent?.action == ACTION_PREVIEW
        val prayerName = intent?.getStringExtra(PrayerAlerts.EXTRA_PRAYER_NAME)
        if (!isPreview && !PrayerAlerts.isAdhanEnabled(this) &&
            (prayerName == null ||
                (!PrayerAlerts.isPrayerAdhanEnabled(this, prayerName) &&
                    !PrayerAlerts.shouldPlayDefaultVideoAudio(this, prayerName)))
        ) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        PrayerAlerts.createChannels(this)
        val openApp = Intent(this, MainActivity::class.java).apply {
            setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val contentIntent = PendingIntent.getActivity(this, PrayerAlerts.PLAYBACK_ID, openApp, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopIntent = Intent(this, AdhanPlaybackService::class.java).setAction(ACTION_STOP)
        val stopPendingIntent = PendingIntent.getService(this, PrayerAlerts.PLAYBACK_ID + 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, PrayerAlerts.PLAYBACK_CHANNEL)
            .setSmallIcon(R.drawable.ic_status_thbat)
            .setCustomContentView(PrayerAlerts.messageViews(this, "ثبات", "جاري تشغيل الأذان", "إيقاف الأذان", stopPendingIntent))
            .setCustomBigContentView(PrayerAlerts.messageViews(this, "ثبات", "جاري تشغيل الأذان", "إيقاف الأذان", stopPendingIntent))
            .setContentIntent(contentIntent)
            .addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopPendingIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        startForeground(PrayerAlerts.PLAYBACK_ID, notification)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audioAttributes)
            .setOnAudioFocusChangeListener(audioFocusListener)
            .setWillPauseWhenDucked(true)
            .build()
        audioFocusRequest = focusRequest
        if (audioManager?.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            abandonAudioFocus()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
            return START_NOT_STICKY
        }
        player?.let { old ->
            runCatching { if (old.isPlaying) old.stop() }
            runCatching { old.release() }
        }
        val customUri = PrayerAlerts.adhanAudioUri(this)?.let(Uri::parse)
        fun startCandidate(candidate: MediaPlayer?): Boolean {
            if (candidate == null) return false
            return runCatching {
                candidate.setAudioAttributes(audioAttributes)
                candidate.setOnCompletionListener { stopSelf() }
                candidate.setOnErrorListener { _, _, _ -> stopSelf(); true }
                candidate.start()
            }.isSuccess
        }

        val customPlayer = customUri?.let { uri ->
            runCatching { MediaPlayer.create(this, uri) }.getOrNull()
        }
        if (startCandidate(customPlayer)) {
            player = customPlayer
        } else {
            runCatching { customPlayer?.release() }
            val fallbackPlayer = runCatching { MediaPlayer.create(this, R.raw.adhan) }.getOrNull()
            if (startCandidate(fallbackPlayer)) {
                player = fallbackPlayer
            } else {
                runCatching { fallbackPlayer?.release() }
                player = null
            }
        }
        if (player == null) stopSelf()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        player?.let { current ->
            runCatching { if (current.isPlaying) current.stop() }
            runCatching { current.release() }
        }
        player = null
        abandonAudioFocus()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
