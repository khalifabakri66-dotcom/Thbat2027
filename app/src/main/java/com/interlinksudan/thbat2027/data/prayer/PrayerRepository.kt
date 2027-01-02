package com.interlinksudan.thbat2027.data.prayer

import android.content.Context
import com.batoulapps.adhan.Prayer
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.prayer.DailyPrayerTimes
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import com.interlinksudan.thbat2027.prayer.PrayerMoment
import java.time.LocalDate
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
    private val appContext = context.applicationContext

    override fun calculateSchedule(city: City): DailyPrayerTimes =
        PrayerCalculator.calculate(city, context = appContext)

    override fun calculateForDate(city: City, date: LocalDate): List<PrayerMoment> =
        PrayerCalculator.calculateForDate(city, date, appContext)

    override fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate =
        PrayerCalculator.shariaDate(civilDate, nowMillis, maghribMillis)

    override fun formatTime(date: Date): String = PrayerCalculator.formatTime(date)

    override fun hasManualTime(prayer: Prayer): Boolean =
        PrayerCalculator.hasActiveManualTime(appContext, prayer)

    override fun saveManualTime(prayer: Prayer, hour: Int, minute: Int) {
        PrayerCalculator.saveManualTime(appContext, prayer, hour, minute)
    }
}
