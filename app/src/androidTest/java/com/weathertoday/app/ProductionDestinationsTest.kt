package com.weathertoday.app

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.viewModelScope
import com.weathertoday.app.data.repository.DemoScenario
import com.weathertoday.app.data.repository.demoForecast
import com.weathertoday.app.domain.model.*
import com.weathertoday.app.domain.repository.*
import com.weathertoday.app.ui.theme.WeatherTodayTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

class ProductionDestinationsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun dashboardShowsLoadingThenErrorAndRetryRecovers() {
        val response = CompletableDeferred<ForecastSnapshot>()
        showApp(weather = { force ->
            if (force) forecast else response.await()
        })
        compose.onNodeWithText("Loading weather").assertIsDisplayed()
        response.completeExceptionally(IllegalStateException("Test forecast error"))
        awaitText("Weather is temporarily unavailable")
        compose.onNodeWithText("Retry").performClick()
        awaitText("27°C")
        compose.onNodeWithText("Weather is temporarily unavailable").assertDoesNotExist()
    }

    @Test
    fun searchShowsLoadingThenErrorAndRetryDisplaysResults() {
        val response = CompletableDeferred<Result<List<City>>>()
        val london = popularCities[2]
        var attempts = 0
        showApp(search = {
            if (++attempts == 1) response.await() else Result.success(listOf(london))
        })
        compose.onNodeWithText("Search").performClick()
        compose.onNodeWithText("City or postal code").performTextInput("London")
        compose.onNodeWithContentDescription("Searching for cities").assertIsDisplayed()
        response.complete(Result.failure(IllegalStateException("Test geocoding error")))
        awaitText("Search is unavailable")
        compose.onNodeWithText("Retry").performClick()
        awaitText("England, United Kingdom")
        compose.onNodeWithText("England, United Kingdom").performClick()
        awaitText("Change city")
    }

    private fun awaitText(text: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun showApp(
        weather: suspend (Boolean) -> ForecastSnapshot = { forecast },
        search: suspend () -> Result<List<City>> = { Result.success(emptyList()) }
    ) {
        compose.setContent {
            val model = remember {
                DashboardViewModel(
                    object : WeatherRepository {
                        override fun observe(city: City) = flowOf<ForecastSnapshot?>(null)
                        override val favourites = flowOf(emptyList<City>())
                        override suspend fun saveFavourite(city: City, saved: Boolean) = Unit
                        override suspend fun refresh(city: City, force: Boolean) = weather(force)
                        override suspend fun getForecast(latitude: Double, longitude: Double) =
                            flowOf(Result.success(forecast.weather))
                    },
                    object : SettingsRepository {
                        private val saved = kotlinx.coroutines.flow.MutableStateFlow(SavedDashboardPreferences())
                        override val dashboardPreferences = saved
                        override val temperatureUnit = flowOf(TemperatureUnit.CELSIUS)
                        override val windSpeedUnit = flowOf(WindSpeedUnit.KM_H)
                        override suspend fun selectCity(city: City) { saved.value = SavedDashboardPreferences(city = city) }
                        override suspend fun setTheme(theme: String) = Unit
                        override suspend fun setDemoScenario(scenario: String?) = Unit
                        override suspend fun clearRecentCities() = Unit
                        override suspend fun setTemperatureUnit(unit: TemperatureUnit) = Unit
                        override suspend fun setWindSpeedUnit(unit: WindSpeedUnit) = Unit
                    },
                    object : SearchRepository {
                        override suspend fun searchCities(query: String) = flow { emit(search()) }
                    },
                    object : ConnectivityMonitor { override val online = flowOf(true) }
                )
            }
            DisposableEffect(model) { onDispose { model.viewModelScope.cancel() } }
            WeatherTodayTheme {
                WeatherTodayApp(model, {}, null, false, {}, {})
            }
        }
    }

    private val forecast = demoForecast(Bengaluru, DemoScenario.SUNNY)
}
