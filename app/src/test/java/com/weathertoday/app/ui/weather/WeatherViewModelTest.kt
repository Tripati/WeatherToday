package com.weathertoday.app.ui.weather

import app.cash.turbine.test
import com.weathertoday.app.domain.model.CurrentWeather
import com.weathertoday.app.domain.model.WeatherForecast
import com.weathertoday.app.domain.repository.WeatherRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val weatherRepository: WeatherRepository = mockk()
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = WeatherViewModel(weatherRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun successful_forecast_fetch() = runTest(testDispatcher) {
        val forecast = WeatherForecast(
            latitude = 51.5,
            longitude = -0.1,
            timezone = "UTC",
            currentWeather = CurrentWeather("2026-12-03T12:00", 20.0, 50, 19.0, 0, 10.0),
            hourlyForecast = emptyList(),
            dailyForecast = emptyList()
        )
        coEvery { weatherRepository.getForecast(51.5, -0.1) } returns flowOf(Result.success(forecast))

        viewModel.uiState.test {
            assertEquals(WeatherUiState.Loading, awaitItem())

            viewModel.loadForecast(51.5, -0.1)

            val successState = awaitItem() as WeatherUiState.Success
            assertEquals(forecast, successState.weather)
        }
    }

    @Test
    fun forecast_network_failure() = runTest(testDispatcher) {
        coEvery { weatherRepository.getForecast(51.5, -0.1) } returns flowOf(Result.failure(IOException("Network error")))

        viewModel.uiState.test {
            assertEquals(WeatherUiState.Loading, awaitItem())

            viewModel.loadForecast(51.5, -0.1)

            val errorState = awaitItem() as WeatherUiState.Error
            assertEquals("Network error", errorState.message)
        }
    }
}
