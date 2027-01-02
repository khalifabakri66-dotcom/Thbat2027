package com.interlinksudan.thbat2027.data.home

import android.content.Context
import com.batoulapps.adhan.Prayer
import java.util.Date
import com.interlinksudan.thbat2027.data.prayer.PrayerDataSource
import com.interlinksudan.thbat2027.data.prayer.PrayerRepository
import com.interlinksudan.thbat2027.data.notifications.PrayerNotificationRepository
import com.interlinksudan.thbat2027.prayer.DailyPrayerTimes
import com.interlinksudan.thbat2027.prayer.PrayerMoment
import java.time.LocalDate

interface HomeDataSource {
    fun calculateSchedule(city: com.interlinksudan.thbat2027.data.City): DailyPrayerTimes
    fun calculatePrayerMoments(city: com.interlinksudan.thbat2027.data.City, date: LocalDate): List<PrayerMoment>
    fun calculatePrayerMomentsForDate(city: com.interlinksudan.thbat2027.data.City, date: LocalDate): List<PrayerMoment>
    fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate
    fun formatPrayerTime(date: Date): String
    fun hasManualPrayerTime(prayer: Prayer): Boolean

    fun loadBirthday(): LocalDate?
    fun saveBirthday(date: LocalDate)
    fun loadCardOrder(): List<String>
    fun saveCardOrder(order: List<String>)
    fun saveManualPrayerTime(prayer: Prayer, hour: Int, minute: Int)
    fun refreshPrayerAlerts(city: com.interlinksudan.thbat2027.data.City)
}

class HomeRepository(context: Context, private val prayerRepository: PrayerDataSource = PrayerRepository(context), private val notificationRepository: PrayerNotificationRepository = PrayerNotificationRepository(context)) : HomeDataSource {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)
    private val prayerTimesRepository = PrayerTimesRepository(appContext)

    override fun calculateSchedule(city: com.interlinksudan.thbat2027.data.City): DailyPrayerTimes =
        prayerRepository.calculateSchedule(city)

    override fun calculatePrayerMoments(city: com.interlinksudan.thbat2027.data.City, date: LocalDate): List<PrayerMoment> =
        prayerRepository.calculateForDate(city, date)

    override fun calculatePrayerMomentsForDate(city: com.interlinksudan.thbat2027.data.City, date: LocalDate): List<PrayerMoment> =
        prayerRepository.calculateForDate(city, date)

    override fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate =
        prayerRepository.shariaDate(civilDate, nowMillis, maghribMillis)

    override fun formatPrayerTime(date: Date): String = prayerRepository.formatTime(date)

    override fun hasManualPrayerTime(prayer: Prayer): Boolean =
        prayerRepository.hasManualTime(prayer)

    override fun loadBirthday(): LocalDate? = preferences.getString("birthday_date", null)
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    override fun saveBirthday(date: LocalDate) {
        preferences.edit().putString("birthday_date", date.toString()).apply()
    }

    override fun loadCardOrder(): List<String> {
        val restored = preferences.getString("home_card_order", null)
            ?.split(",")?.filter { it in DEFAULT_HOME_CARD_ORDER }?.distinct().orEmpty()
        return restored + DEFAULT_HOME_CARD_ORDER.filterNot { it in restored }
    }

    override fun saveCardOrder(order: List<String>) {
        preferences.edit().putString("home_card_order", order.joinToString(",")).apply()
    }

    override fun saveManualPrayerTime(prayer: Prayer, hour: Int, minute: Int) {
        prayerRepository.saveManualTime(prayer, hour, minute)
    }

    override fun refreshPrayerAlerts(city: com.interlinksudan.thbat2027.data.City) {
        notificationRepository.configure(city)
    }

    companion object {
        val DEFAULT_HOME_CARD_ORDER = listOf(
            "prayer", "prayer_times", "occasion", "moon", "weather", "friday", "birthday",
            "quran", "duas", "adhkar", "asma_allah", "ruqyah", "prophets_stories",
            "seerah", "islamic_wallpapers", "qibla", "zakat"
        )
    }
}
