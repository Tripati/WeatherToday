package com.weathertoday.app

import androidx.lifecycle.viewModelScope
import com.weathertoday.app.data.repository.DemoScenario
import com.weathertoday.app.data.repository.demoForecast
import com.weathertoday.app.domain.model.Bengaluru
import com.weathertoday.app.domain.model.popularCities
import com.weathertoday.app.domain.repository.*
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    private val cached = demoForecast(Bengaluru, DemoScenario.SUNNY)
    private val weather = mockk<WeatherRepository>()
    private val search = mockk<SearchRepository>()
    private val settings = mockk<SettingsRepository>()
    private val prefs = MutableStateFlow(SavedDashboardPreferences())
    private val network = MutableStateFlow(true)

    @Test
    fun liveSuccessAndHttpFailureRetry() = testDashboard { model ->
        val fresh = cached.copy(updated = cached.updated + 1)
        coEvery { weather.refresh(Bengaluru, false) } throws mockk<HttpException>()
        coEvery { weather.refresh(Bengaluru, true) } returns fresh
        runCurrent()
        assertTrue(model.state.value.error)
        assertFalse(model.state.value.offline)
        model.refresh()
        runCurrent()
        assertEquals(fresh, model.state.value.snapshot)
        assertFalse(model.state.value.error)
    }

    @Test
    fun resumeRechecksFreshnessWithoutAConnectivityChange() = testDashboard { model ->
        val updated = cached.copy(updated = cached.updated + 1)
        coEvery { weather.refresh(Bengaluru, false) } returnsMany listOf(cached, updated)
        runCurrent()
        assertEquals(cached, model.state.value.snapshot)

        model.refreshOnResume()
        runCurrent()

        assertEquals(updated, model.state.value.snapshot)
        coVerify(exactly = 2) { weather.refresh(Bengaluru, false) }
        coVerify(exactly = 0) { weather.refresh(any(), true) }
    }

    @Test
    fun resumeWhileOfflineDoesNotRequestWeather() = testDashboard { model ->
        network.value = false
        every { weather.observe(Bengaluru) } returns flowOf(cached)
        runCurrent()

        model.refreshOnResume()
        runCurrent()

        assertEquals(cached, model.state.value.snapshot)
        assertTrue(model.state.value.offline)
        coVerify(exactly = 0) { weather.refresh(any(), any()) }
    }

    @Test
    fun networkFailurePreservesCachedForecast() = testDashboard { model ->
        every { weather.observe(Bengaluru) } returns flowOf(cached)
        coEvery { weather.refresh(Bengaluru, false) } throws IOException()
        runCurrent()
        assertEquals(cached, model.state.value.snapshot)
        assertTrue(model.state.value.offline)
        assertFalse(model.state.value.loading)
    }

    @Test
    fun disconnectedDashboardRendersCacheWithoutAnotherRequest() = testDashboard { model ->
        network.value = false
        every { weather.observe(Bengaluru) } returns flowOf(cached)
        runCurrent()
        assertEquals(cached, model.state.value.snapshot)
        assertTrue(model.state.value.offline)
        coVerify(exactly = 0) { weather.refresh(any(), any()) }
    }

    @Test
    fun replacingQueryCancelsInFlightRequest() = testDashboard { model ->
        var cancelled = false
        val london = popularCities[2]
        coEvery { search.searchCities("Paris") } returns flow {
            try { awaitCancellation() } finally { cancelled = true }
        }
        coEvery { search.searchCities("London") } returns flowOf(Result.success(listOf(london)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.results.collect() }
        model.query("Paris")
        advanceTimeBy(301)
        runCurrent()
        coVerify(exactly = 1) { search.searchCities("Paris") }
        model.query("London")
        advanceTimeBy(301)
        runCurrent()
        assertTrue(cancelled)
        assertEquals(SearchUiState.Results(listOf(london)), model.results.value)
    }

    @Test
    fun productionSearchDistinguishesEmptyResultsFromFailureAndRetries() = testDashboard { model ->
        coEvery { search.searchCities("London") } returns flowOf(Result.success(emptyList()))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.results.collect() }
        model.query("London")
        advanceTimeBy(301)
        assertEquals(SearchUiState.Results(emptyList()), model.results.value)

        coEvery { search.searchCities("London") } returns flowOf(Result.failure(IOException()))
        model.retrySearch()
        advanceTimeBy(301)
        assertTrue(model.results.value is SearchUiState.Error)

        val london = popularCities[2]
        coEvery { search.searchCities("London") } returns flowOf(Result.success(listOf(london)))
        model.retrySearch()
        advanceTimeBy(301)
        assertEquals(SearchUiState.Results(listOf(london)), model.results.value)
    }

    @Test
    fun manualSelectionInvalidatesEarlierDeviceLocation() = testDashboard { model ->
        val london = popularCities[2]
        val device = Bengaluru.copy(deviceLocation = true)
        coEvery { settings.selectCity(london) } coAnswers { prefs.value = SavedDashboardPreferences(city = london) }
        runCurrent()
        val pending = model.beginDeviceLocation()
        model.select(london)
        model.selectDevice(device, pending)
        runCurrent()
        assertEquals(london, model.state.value.city)
        val current = model.beginDeviceLocation()
        model.selectDevice(device, current)
        runCurrent()
        assertEquals(device, model.state.value.city)
    }

    private fun testDashboard(assertions: suspend TestScope.(DashboardViewModel) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        every { settings.dashboardPreferences } returns prefs
        every { weather.favourites } returns flowOf(emptyList())
        every { weather.observe(any()) } returns flowOf(null)
        coEvery { weather.refresh(any(), any()) } returns cached
        val model = DashboardViewModel(weather, settings, search, object : ConnectivityMonitor {
            override val online = network
        })
        try {
            assertions(model)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }
}
