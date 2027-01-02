package com.interlinksudan.thbat2027.data.home

import android.content.Context
import com.batoulapps.adhan.Prayer
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import java.time.LocalDate

interface HomeDataSource {
    override fun loadBirthday(): LocalDate?
    override fun saveBirthday(date: LocalDate)
    override fun loadCardOrder(): List<String>
    override fun saveCardOrder(order: List<String>)
    override fun saveManualPrayerTime(prayer: Prayer, hour: Int, minute: Int)
}

class HomeRepository(context: Context) : HomeDataSource {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("thbat_preferences", Context.MODE_PRIVATE)

    fun loadBirthday(): LocalDate? = preferences.getString("birthday_date", null)
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    fun saveBirthday(date: LocalDate) {
        preferences.edit().putString("birthday_date", date.toString()).apply()
    }

    fun loadCardOrder(): List<String> {
        val restored = preferences.getString("home_card_order", null)
            ?.split(",")?.filter { it in DEFAULT_HOME_CARD_ORDER }?.distinct().orEmpty()
        return restored + DEFAULT_HOME_CARD_ORDER.filterNot { it in restored }
    }

    fun saveCardOrder(order: List<String>) {
        preferences.edit().putString("home_card_order", order.joinToString(",")).apply()
    }

    fun saveManualPrayerTime(prayer: Prayer, hour: Int, minute: Int) {
        PrayerCalculator.saveManualTime(appContext, prayer, hour, minute)
    }

    companion object {
        val DEFAULT_HOME_CARD_ORDER = listOf(
            "prayer", "prayer_times", "occasion", "moon", "weather", "friday", "birthday",
            "quran", "duas", "adhkar", "asma_allah", "ruqyah", "prophets_stories",
            "seerah", "islamic_wallpapers", "qibla", "zakat"
        )
    }
}
