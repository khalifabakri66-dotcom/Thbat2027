package com.interlinksudan.thbat2027.notifications

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.interlinksudan.thbat2027.prayer.PrayerCalculator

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
            PrayerCalculator.calculate(city).moments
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
