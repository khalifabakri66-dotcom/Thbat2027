package com.interlinksudan.thbat2027

import com.interlinksudan.thbat2027.ui.app.AppNavigationViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class AppNavigationViewModelTest {

    @Test
    fun settingsCanBeOpenedAndClosedWithoutOpeningAdhanDetails() {
        val viewModel = AppNavigationViewModel()

        viewModel.openSettings()
        assertEquals(true, viewModel.state.value.showSettings)
        assertEquals(false, viewModel.state.value.showAdhanDetails)

        viewModel.closeSettings()
        assertEquals(false, viewModel.state.value.showSettings)
        assertEquals(false, viewModel.state.value.showAdhanDetails)
    }

    @Test
    fun openingSettingsClosesAdhanDetails() {
        val viewModel = AppNavigationViewModel()

        viewModel.openAdhanDetails()
        assertEquals(true, viewModel.state.value.showAdhanDetails)

        viewModel.openSettings()
        assertEquals(true, viewModel.state.value.showSettings)
        assertEquals(false, viewModel.state.value.showAdhanDetails)
    }

    @Test
    fun closingAdhanDetailsReturnsToHomeState() {
        val viewModel = AppNavigationViewModel()

        viewModel.openAdhanDetails()
        viewModel.closeAdhanDetails()

        assertEquals(false, viewModel.state.value.showSettings)
        assertEquals(false, viewModel.state.value.showAdhanDetails)
    }

    @Test
    fun openingAdhanDetailsClosesSettings() {
        val viewModel = AppNavigationViewModel()

        viewModel.openSettings()
        viewModel.openAdhanDetails()

        assertEquals(false, viewModel.state.value.showSettings)
        assertEquals(true, viewModel.state.value.showAdhanDetails)
    }
}
