package com.interlinksudan.thbat2027.data.prayer

import android.content.Context
import com.batoulapps.adhan.Prayer
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.prayer.DailyPrayerTimes
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import com.interlinksudan.thbat2027.prayer.PrayerMoment
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

interface PrayerDataSource {
    fun calculateSchedule(city: City): DailyPrayerTimes
    fun calculateForDate(city: City, date: LocalDate): List<PrayerMoment>
    fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate
    fun formatTime(date: Date): String
    fun hasManualTime(prayer: Prayer): Boolean
    fun saveManualTime(prayer: Prayer, hour: Int, minute: Int)
}

class PrayerRepository(context: Context) : PrayerDataSource {
    private val preferences = context.applicationContext.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)
    private val zone = ZoneId.of("Africa/Khartoum")

    override fun calculateSchedule(city: City): DailyPrayerTimes {
        val todayDate = LocalDate.now(zone)
        val today = calculateForDate(city, todayDate)
        val now = Date()
        val next = today.filter { it.prayer != Prayer.SUNRISE && it.time.after(now) }
            .minByOrNull { it.time.time }
            ?: calculateForDate(city, todayDate.plusDays(1))
                .filter { it.prayer != Prayer.SUNRISE }
                .minBy { it.time.time }
        return DailyPrayerTimes(today, next)
    }

    override fun calculateForDate(city: City, date: LocalDate): List<PrayerMoment> {
        val calculated = PrayerCalculator.calculateForDate(city, date)
        val now = System.currentTimeMillis()
        return calculated.map { moment ->
            if (moment.prayer == Prayer.SUNRISE) return@map moment
            val key = moment.prayer.name
            val expiry = preferences.getLong("manual_prayer_expiry_$key", 0L)
            val minuteOfDay = preferences.getInt("manual_prayer_minute_$key", -1)
            if (expiry <= now || minuteOfDay !in 0..1439) {
                if (expiry != 0L && expiry <= now) {
                    preferences.edit().remove("manual_prayer_expiry_$key")
                        .remove("manual_prayer_minute_$key").apply()
                }
                moment
            } else {
                moment.copy(time = PrayerCalculator.manualPrayerTime(date, minuteOfDay))
            }
        }
    }

    override fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate =
        PrayerCalculator.shariaDate(civilDate, nowMillis, maghribMillis)

    override fun formatTime(date: Date): String = PrayerCalculator.formatTime(date)

    override fun hasManualTime(prayer: Prayer): Boolean {
        if (prayer == Prayer.SUNRISE) return false
        val key = prayer.name
        return preferences.getLong("manual_prayer_expiry_$key", 0L) > System.currentTimeMillis() &&
            preferences.getInt("manual_prayer_minute_$key", -1) in 0..1439
    }

    override fun saveManualTime(prayer: Prayer, hour: Int, minute: Int) {
        if (prayer == Prayer.SUNRISE || hour !in 0..23 || minute !in 0..59) return
        val key = prayer.name
        preferences.edit()
            .putInt("manual_prayer_minute_$key", hour * 60 + minute)
            .putLong("manual_prayer_expiry_$key", System.currentTimeMillis() + 72L * 60L * 60L * 1000L)
            .apply()
    }
}
