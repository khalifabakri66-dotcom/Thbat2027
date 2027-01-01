package com.interlinksudan.thbat2027.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.interlinksudan.thbat2027.MainActivity
import com.interlinksudan.thbat2027.R
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import com.batoulapps.adhan.Prayer
import java.time.LocalDate
import java.time.ZoneId

// Notification sound policy: default phone sound except silent Fajr reminder.
object DailyVerseAlerts {
    const val SOUND_CHANNEL = "thbat_daily_verses_sound_v1"
    const val SILENT_CHANNEL = "thbat_daily_verses_silent_v1"
    private const val EXTRA_VERSE_INDEX = "daily_verse_index"
    private const val REQUEST_BASE = 7300
    private const val NOTIFICATION_BASE = 7400
    private val zone = ZoneId.of("Africa/Khartoum")

    private data class VerseReminder(
        val prayer: Prayer,
        val label: String,
        val offsetMinutes: Long,
        val surahAndAyah: String,
        val text: String
    )

    private val reminders = listOf(
        VerseReminder(Prayer.FAJR, "الفجر", 0, "سورة البقرة • الآية 3",
            "الَّذِينَ يُؤْمِنُونَ بِالْغَيْبِ وَيُقِيمُونَ الصَّلَاةَ وَمِمَّا رَزَقْنَاهُمْ يُنْفِقُونَ"),
        VerseReminder(Prayer.DHUHR, "الظهر", -10, "سورة النساء • الآية 103",
            "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا"),
        VerseReminder(Prayer.ASR, "العصر", -10, "سورة مريم • الآية 59",
            "فَخَلَفَ مِنْ بَعْدِهِمْ خَلْفٌ أَضَاعُوا الصَّلَاةَ وَاتَّبَعُوا الشَّهَوَاتِ فَسَوْفَ يَلْقَوْنَ غَيًّا"),
        VerseReminder(Prayer.MAGHRIB, "المغرب", 20, "سورة العنكبوت • الآية 45",
            "اتْلُ مَا أُوحِيَ إِلَيْكَ مِنَ الْكِتَابِ وَأَقِمِ الصَّلَاةَ إِنَّ الصَّلَاةَ تَنْهَىٰ عَنِ الْفَحْشَاءِ وَالْمُنْكَرِ وَلَذِكْرُ اللَّهِ أَكْبَرُ وَاللَّهُ يَعْلَمُ مَا تَصْنَعُونَ"),
        VerseReminder(Prayer.ISHA, "العشاء", 20, "سورة البقرة • الآية 153",
            "يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ")
    )

    fun schedule(context: Context, city: City) {
        createChannels(context)
        reminders.indices.forEach { scheduleOne(context, city, it) }
    }

    private fun scheduleOne(context: Context, city: City, index: Int) {
        val reminder = reminders[index]
        val now = System.currentTimeMillis()
        val today = LocalDate.now(zone)
        val triggerAt = listOf(today, today.plusDays(1), today.plusDays(2))
            .asSequence()
            .mapNotNull { date ->
                PrayerCalculator.calculateForDate(city, date, context)
                    .firstOrNull { it.prayer == reminder.prayer }
                    ?.time?.time?.plus(reminder.offsetMinutes * 60_000L)
            }
            .firstOrNull { it > now } ?: return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(context, index)
        if (Build.VERSION.SDK_INT >= 31 && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun pendingIntent(context: Context, index: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context, REQUEST_BASE + index,
            Intent(context, DailyVerseAlertReceiver::class.java).putExtra(EXTRA_VERSE_INDEX, index),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun deliver(context: Context, index: Int) {
        if (index !in reminders.indices) return
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        createChannels(context)
        val reminder = reminders[index]
        val openApp = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context, NOTIFICATION_BASE + index, openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val channel = if (reminder.prayer == Prayer.FAJR) SILENT_CHANNEL else SOUND_CHANNEL
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_status_thbat)
            .setContentTitle("آية الصلاة اليومية • ${reminder.label}")
            .setContentText(reminder.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${reminder.text}\n\n${reminder.surahAndAyah}"))
            .setSubText(reminder.surahAndAyah)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_BASE + index, notification)
    }

    private fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        manager.createNotificationChannel(
            NotificationChannel(SOUND_CHANNEL, "آيات الصلاة اليومية", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "تذكير بالآيات المرتبطة بمواقيت الصلاة بصوت إشعار الهاتف الافتراضي"
                setSound(Settings.System.DEFAULT_NOTIFICATION_URI, audioAttributes)
                enableVibration(true)
                setShowBadge(false)
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(SILENT_CHANNEL, "آيات الصلاة اليومية • الفجر", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "تذكير الفجر صامت حتى لا يتداخل مع صوت الأذان"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
            }
        )
    }

    fun rescheduleAfterDelivery(context: Context, index: Int) {
        if (index in reminders.indices) scheduleOne(context, PrayerAlerts.selectedCity(context), index)
    }

    fun reminderIndexFrom(intent: Intent?): Int = intent?.getIntExtra(EXTRA_VERSE_INDEX, -1) ?: -1
}

class DailyVerseAlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val index = DailyVerseAlerts.reminderIndexFrom(intent)
        if (index !in 0..4) return
        DailyVerseAlerts.deliver(context, index)
        DailyVerseAlerts.rescheduleAfterDelivery(context, index)
    }
}
