package com.interlinksudan.thbat2027.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.batoulapps.adhan.Prayer
import com.interlinksudan.thbat2027.data.home.HomeRepository
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.prayer.DailyPrayerTimes
import com.interlinksudan.thbat2027.prayer.PrayerMoment
import com.interlinksudan.thbat2027.prayer.MoonPhase
import com.interlinksudan.thbat2027.prayer.MoonPhaseCalculator
import com.interlinksudan.thbat2027.domain.islamic.nextIslamicOccasion as calculateNextIslamicOccasion
import com.interlinksudan.thbat2027.data.home.HomeDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Date

data class HomeState(
    val birthdayDate: LocalDate?,
    val cardOrder: List<String>,
    val manualTimesRevision: Int = 0,
    val nowMillis: Long = System.currentTimeMillis()
)

class HomeViewModel(private val repository: HomeDataSource) : ViewModel() {
    private val _state = MutableStateFlow(
        HomeState(repository.loadBirthday(), repository.loadCardOrder())
    )
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                _state.update { it.copy(nowMillis = System.currentTimeMillis()) }
                delay(1_000L)
            }
        }
    }

    fun calculateSchedule(city: City): DailyPrayerTimes =
        repository.calculateSchedule(city)

    fun calculatePrayerMoments(city: City, date: LocalDate): List<PrayerMoment> =
        repository.calculatePrayerMoments(city, date)

    fun calculatePrayerMomentsForDate(city: City, date: LocalDate): List<PrayerMoment> =
        repository.calculatePrayerMomentsForDate(city, date)

    fun shariaDate(civilDate: LocalDate, nowMillis: Long, maghribMillis: Long): LocalDate =
        repository.shariaDate(civilDate, nowMillis, maghribMillis)

    fun formatPrayerTime(date: Date): String = repository.formatPrayerTime(date)

    fun hasManualPrayerTime(prayer: Prayer): Boolean = repository.hasManualPrayerTime(prayer)

    fun calculateMoonPhase(nowMillis: Long): MoonPhase = MoonPhaseCalculator.calculate(nowMillis)

    fun nextIslamicOccasion(date: LocalDate): Pair<String, LocalDate> = calculateNextIslamicOccasion(date)

    fun saveBirthday(date: LocalDate) {
        repository.saveBirthday(date)
        _state.update { it.copy(birthdayDate = date) }
    }

    fun reorderCards(fromIndex: Int, toIndex: Int) {
        val current = _state.value.cardOrder
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val updated = current.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        repository.saveCardOrder(updated)
        _state.update { it.copy(cardOrder = updated) }
    }

    fun refreshPrayerAlerts(city: City) {
        repository.refreshPrayerAlerts(city)
    }

    fun saveManualPrayerTime(prayer: Prayer, hour: Int, minute: Int) {
        repository.saveManualPrayerTime(prayer, hour, minute)
        _state.update { it.copy(manualTimesRevision = it.manualTimesRevision + 1) }
    }
}

class HomeViewModelFactory(private val applicationContext: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return HomeViewModel(HomeRepository(applicationContext)) as T
    }
}
