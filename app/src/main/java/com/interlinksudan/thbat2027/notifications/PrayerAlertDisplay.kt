package com.interlinksudan.thbat2027.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.interlinksudan.thbat2027.MainActivity
import com.interlinksudan.thbat2027.R

/** Builds and posts user-facing prayer-time notifications. */
internal object PrayerAlertDisplay {
        fun showPrayerScreenAlert(context: Context, prayerName: String, prayerLabel: String) {
            if (!PrayerAlerts.isPrayerScreenEnabled(context, prayerName)) return
            if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) return
            PrayerAlerts.createChannels(context)
            val requestCode = PrayerAlerts.SCREEN_ID + prayerName.hashCode().and(0x0fff)
            val openScreen = Intent(context, MainActivity::class.java).apply {
                setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(MainActivity.EXTRA_OPEN_ADHAN_SCREEN, true)
            }
            val screenIntent = PendingIntent.getActivity(
                context, requestCode, openScreen,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notificationBuilder = NotificationCompat.Builder(context, PrayerAlerts.SCREEN_CHANNEL)
                .setSmallIcon(R.drawable.ic_status_thbat)
                .setCustomContentView(PrayerAlerts.messageViews(context, "حان وقت صلاة $prayerLabel", "شاشة الأذان"))
                .setCustomBigContentView(PrayerAlerts.messageViews(context, "حان وقت صلاة $prayerLabel", "شاشة الأذان"))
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
            PrayerAlerts.createChannels(context)
            val openApp = Intent(context, MainActivity::class.java).apply {
                setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            val contentIntent = PendingIntent.getActivity(
                context, PrayerAlerts.STATUS_ID + prayerLabel.hashCode().and(0x0fff), openApp,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, PrayerAlerts.ADHAN_FALLBACK_CHANNEL)
                .setSmallIcon(R.drawable.ic_status_thbat)
                .setCustomContentView(PrayerAlerts.messageViews(context, "حان وقت صلاة $prayerLabel", "تعذّر تشغيل ملف الأذان في الخلفية. اسمح بالتنبيهات الدقيقة لتشغيله في موعده."))
                .setCustomBigContentView(PrayerAlerts.messageViews(context, "حان وقت صلاة $prayerLabel", "تعذّر تشغيل ملف الأذان في الخلفية. اسمح بالتنبيهات الدقيقة لتشغيله في موعده."))
                .setContentIntent(contentIntent)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setTimeoutAfter(120_000L)
                .build()
            NotificationManagerCompat.from(context).notify(7100 + prayerLabel.hashCode().and(0x0fff), notification)
        }
}
