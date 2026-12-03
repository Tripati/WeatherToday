package com.weathertoday.app.ui.settings

import app.cash.turbine.test
import com.weathertoday.app.domain.model.TemperatureUnit
import com.weathertoday.app.domain.model.WindSpeedUnit
import com.weathertoday.app.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)
    private lateinit var viewModel: SettingsViewModel

    private val tempUnitFlow = MutableStateFlow(TemperatureUnit.CELSIUS)
    private val windUnitFlow = MutableStateFlow(WindSpeedUnit.KM_H)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { settingsRepository.temperatureUnit } returns tempUnitFlow
        coEvery { settingsRepository.windSpeedUnit } returns windUnitFlow

        viewModel = SettingsViewModel(settingsRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initial_state_reflects_repository() = runTest(testDispatcher) {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(TemperatureUnit.CELSIUS, initialState.temperatureUnit)
            assertEquals(WindSpeedUnit.KM_H, initialState.windSpeedUnit)
        }
    }

    @Test
    fun toggling_temperature_unit_calls_repository() = runTest(testDispatcher) {
        viewModel.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify { settingsRepository.setTemperatureUnit(TemperatureUnit.FAHRENHEIT) }
    }

    @Test
    fun toggling_wind_speed_unit_calls_repository() = runTest(testDispatcher) {
        viewModel.setWindSpeedUnit(WindSpeedUnit.MPH)
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify { settingsRepository.setWindSpeedUnit(WindSpeedUnit.MPH) }
    }
}
