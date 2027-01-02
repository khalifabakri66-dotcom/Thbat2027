package com.interlinksudan.thbat2027.prayer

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

/** Pure prayer-time domain calculations; Android services and persistence belong in data-layer repositories. */
object PrayerCalculator {
    private val zone = TimeZone.getTimeZone("Africa/Khartoum")
    private val zoneId = ZoneId.of("Africa/Khartoum")

    fun calculate(city: City, date: LocalDate = LocalDate.now(zoneId)): DailyPrayerTimes {
        val today = calculateForDate(city, date)
        val now = Date()
        val next = today.filter { it.prayer != Prayer.SUNRISE && it.time.after(now) }
            .minByOrNull { it.time.time }
            ?: calculateForDate(city, date.plusDays(1))
                .filter { it.prayer != Prayer.SUNRISE }
                .minBy { it.time.time }
        return DailyPrayerTimes(today, next)
    }

    internal fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate =
        if (nowMillis >= maghribMillis) civilDate.plusDays(1) else civilDate

    fun calculateForDate(city: City, date: LocalDate): List<PrayerMoment> {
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
        return calculated
    }

    internal fun manualPrayerTime(date: LocalDate, minuteOfDay: Int): Date {
        require(minuteOfDay in 0..1439) { "minuteOfDay must be within a day" }
        return Date.from(date.atStartOfDay(zoneId).plusMinutes(minuteOfDay.toLong()).toInstant())
    }

    fun formatTime(date: Date): String = java.text.SimpleDateFormat("h:mm a", Locale.US).apply {
        timeZone = zone
    }.format(date)
}
