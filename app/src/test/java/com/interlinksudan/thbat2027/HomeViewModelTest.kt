package com.interlinksudan.thbat2027

import com.batoulapps.adhan.Prayer
import com.interlinksudan.thbat2027.data.home.HomeDataSource
import com.interlinksudan.thbat2027.ui.home.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HomeViewModelTest {
    @Test
    fun savingBirthdayUpdatesStateAndRepository() {
        val source = FakeHomeSource()
        val viewModel = HomeViewModel(source)
        val birthday = LocalDate.of(1995, 7, 12)

        viewModel.saveBirthday(birthday)

        assertEquals(birthday, viewModel.state.value.birthdayDate)
        assertEquals(birthday, source.birthday)
    }

    @Test
    fun reorderingCardsPersistsOrder() {
        val source = FakeHomeSource()
        val viewModel = HomeViewModel(source)

        viewModel.reorderCards(0, 2)

        assertEquals(listOf("b", "c", "a"), viewModel.state.value.cardOrder)
        assertEquals(viewModel.state.value.cardOrder, source.order)
    }

    @Test
    fun savingManualPrayerTimeIncrementsRevision() {
        val source = FakeHomeSource()
        val viewModel = HomeViewModel(source)

        viewModel.saveManualPrayerTime(Prayer.FAJR, 5, 15)

        assertEquals(1, viewModel.state.value.manualTimesRevision)
        assertEquals(Prayer.FAJR, source.savedPrayer)
    }

    private class FakeHomeSource : HomeDataSource {
        var birthday: LocalDate? = null
        var order = listOf("a", "b", "c")
        var savedPrayer: Prayer? = null
        override fun loadBirthday() = birthday
        override fun saveBirthday(date: LocalDate) { birthday = date }
        override fun loadCardOrder() = order
        override fun saveCardOrder(order: List<String>) { this.order = order }
        override fun saveManualPrayerTime(prayer: Prayer, hour: Int, minute: Int) {
            savedPrayer = prayer
        }
    }
}
