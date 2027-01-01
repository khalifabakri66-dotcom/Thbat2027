package com.interlinksudan.thbat2027.prayer

import android.content.Context
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.data.DateComponents
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.interlinksudan.thbat2027.data.City
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PrayerMoment(val prayer: Prayer, val name: String, val time: Date)
data class DailyPrayerTimes(val moments: List<PrayerMoment>, val next: PrayerMoment)

object PrayerCalculator {
    private val zone = TimeZone.getTimeZone("Africa/Khartoum")
    private val zoneId = ZoneId.of("Africa/Khartoum")

    fun calculate(city: City, date: LocalDate = LocalDate.now(zoneId), context: Context? = null): DailyPrayerTimes {
        val today = calculateForDate(city, date, context)
        val now = Date()
        val next = today.filter { it.prayer != Prayer.SUNRISE && it.time.after(now) }
            .minByOrNull { it.time.time }
            ?: calculateForDate(city, date.plusDays(1), context)
                .filter { it.prayer != Prayer.SUNRISE }
                .minBy { it.time.time }
        return DailyPrayerTimes(today, next)
    }

    /**
     * Returns the current Islamic civil date. The Hijri day changes at local Maghrib,
     * while prayer calculations continue to use the Gregorian civil date.
     */
    fun currentShariaDate(city: City, nowMillis: Long = System.currentTimeMillis(), context: Context? = null): LocalDate {
        val civilDate = java.time.Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        val maghrib = calculateForDate(city, civilDate, context)
            .first { it.prayer == Prayer.MAGHRIB }.time.time
        return shariaDate(civilDate, nowMillis, maghrib)
    }

    internal fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate =
        if (nowMillis >= maghribMillis) civilDate.plusDays(1) else civilDate

    fun calculateForDate(city: City, date: LocalDate, context: Context? = null): List<PrayerMoment> {
        val coordinates = Coordinates(city.latitude, city.longitude)
        val parameters = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters.apply {
            madhab = Madhab.SHAFI
        }
        val components = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val times = PrayerTimes(coordinates, components, parameters)
        val calculated = listOf(
            PrayerMoment(Prayer.FAJR, "الفجر", times.fajr),
            PrayerMoment(Prayer.SUNRISE, "الشروق", times.sunrise),
            PrayerMoment(Prayer.DHUHR, "الظهر", times.dhuhr),
            PrayerMoment(Prayer.ASR, "العصر", times.asr),
            PrayerMoment(Prayer.MAGHRIB, "المغرب", times.maghrib),
            PrayerMoment(Prayer.ISHA, "العشاء", times.isha)
        )
        if (context == null) return calculated
        val prefs = context.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        return calculated.map { moment ->
            if (moment.prayer == Prayer.SUNRISE) return@map moment
            val key = moment.prayer.name
            val expiry = prefs.getLong("manual_prayer_expiry_$key", 0L)
            val minuteOfDay = prefs.getInt("manual_prayer_minute_$key", -1)
            if (expiry <= now || minuteOfDay !in 0..1439) {
                if (expiry != 0L && expiry <= now) {
                    prefs.edit().remove("manual_prayer_expiry_$key").remove("manual_prayer_minute_$key").apply()
                }
                moment
            } else {
                moment.copy(time = manualPrayerTime(date, minuteOfDay))
            }
        }
    }

    internal fun manualPrayerTime(date: LocalDate, minuteOfDay: Int): Date {
        require(minuteOfDay in 0..1439) { "minuteOfDay must be within a day" }
        return Date.from(date.atStartOfDay(zoneId).plusMinutes(minuteOfDay.toLong()).toInstant())
    }

    fun saveManualTime(context: Context, prayer: Prayer, hour: Int, minute: Int) {
        if (prayer == Prayer.SUNRISE || hour !in 0..23 || minute !in 0..59) return
        val key = prayer.name
        context.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE).edit()
            .putInt("manual_prayer_minute_$key", hour * 60 + minute)
            .putLong("manual_prayer_expiry_$key", System.currentTimeMillis() + 72L * 60L * 60L * 1000L)
            .apply()
    }

    fun hasActiveManualTime(context: Context, prayer: Prayer): Boolean {
        if (prayer == Prayer.SUNRISE) return false
        val prefs = context.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)
        val key = prayer.name
        return prefs.getLong("manual_prayer_expiry_$key", 0L) > System.currentTimeMillis() &&
            prefs.getInt("manual_prayer_minute_$key", -1) in 0..1439
    }

    fun formatTime(date: Date): String = java.text.SimpleDateFormat("h:mm a", Locale.US).apply {
        timeZone = zone
    }.format(date)
}
