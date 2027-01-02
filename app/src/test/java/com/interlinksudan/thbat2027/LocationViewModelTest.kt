package com.interlinksudan.thbat2027

import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.location.DeviceLocationResult
import com.interlinksudan.thbat2027.data.location.LocationDataSource
import com.interlinksudan.thbat2027.data.location.LocationLookup
import com.interlinksudan.thbat2027.ui.location.LocationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

class LocationViewModelTest {
    @Before fun setMainDispatcher() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun resetMainDispatcher() { Dispatchers.resetMain() }

    @Test
    fun successfulLookupPublishesLocationAndMessage() {
        val city = City("أم درمان", "الخرطوم", 15.6445, 32.4777, isDeviceLocation = true, deviceAreaLabel = "الثورة")
        val source = FakeLocationSource(LocationLookup.Success(DeviceLocationResult(city, 15.64, 32.47, "الثورة")))
        val viewModel = LocationViewModel(source)

        viewModel.fetchCurrentLocation(hasFineLocation = true)

        assertFalse(viewModel.state.value.loading)
        assertEquals(city, viewModel.state.value.result?.city)
        assertEquals(true, viewModel.state.value.message.contains("الثورة"))
    }

    @Test
    fun disabledLocationPublishesActionableMessage() {
        val viewModel = LocationViewModel(FakeLocationSource(LocationLookup.Disabled))

        viewModel.fetchCurrentLocation(hasFineLocation = false)

        assertFalse(viewModel.state.value.loading)
        assertEquals(null, viewModel.state.value.result)
        assertEquals(true, viewModel.state.value.message.contains("مغلقة"))
    }

    private class FakeLocationSource(private val result: LocationLookup) : LocationDataSource {
        override fun isLocationEnabled() = result !is LocationLookup.Disabled
        override suspend fun resolveCurrentLocation(hasFineLocation: Boolean) = result
    }
}
