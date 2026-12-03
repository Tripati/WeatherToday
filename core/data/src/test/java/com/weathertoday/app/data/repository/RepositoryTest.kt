package com.weathertoday.app.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.weathertoday.app.data.remote.WeatherApiService
import com.weathertoday.app.data.remote.dto.CityDto
import com.weathertoday.app.data.remote.dto.CurrentDto
import com.weathertoday.app.data.remote.dto.ForecastResponseDto
import com.weathertoday.app.data.remote.dto.GeocodingResponseDto
import com.weathertoday.app.domain.model.Bengaluru
import com.weathertoday.app.domain.model.TemperatureUnit
import com.weathertoday.app.domain.model.WindSpeedUnit
import com.weathertoday.app.domain.model.popularCities
import io.mockk.*
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.HttpException

class RepositoryTest {
    @get:Rule
    val temporary = TemporaryFolder()

    @Test
    fun weatherCachesSuccessAndPreservesSnapshotOnHttpAndNetworkFailure() = runTest {
        val api = mockk<WeatherApiService>()
        val database = mockk<WeatherDatabase>()
        val dao = mockk<WeatherDao>()
        val cached = MutableStateFlow<CachedForecast?>(null)
        every { database.weather() } returns dao
        every { dao.favourites() } returns kotlinx.coroutines.flow.flowOf(emptyList())
        every { dao.observe(Bengaluru.coordinates) } returns cached
        coEvery { dao.cached(Bengaluru.coordinates) } answers { cached.value }
        coEvery { dao.save(any<CachedForecast>()) } coAnswers { cached.value = firstArg() }
        coEvery { api.getForecast(any(), any(), any(), any(), any(), any()) } returns
            ForecastResponseDto(Bengaluru.latitude, Bengaluru.longitude, "Asia/Kolkata",
                currentDto = CurrentDto("2026-12-03T10:15", temperature2m = 25.0))
        val repository = WeatherRepositoryImpl(api, database, Json)

        val first = repository.refresh(Bengaluru, true)
        assertEquals(25.0, first.weather.currentWeather.temperature)
        assertEquals(first, repository.observe(Bengaluru).first())
        assertEquals(first, repository.refresh(Bengaluru))
        coVerify(exactly = 1) { api.getForecast(any(), any(), any(), any(), any(), any()) }

        for (failure in listOf(mockk<HttpException>(), IOException("offline"), CancellationException())) {
            coEvery { api.getForecast(any(), any(), any(), any(), any(), any()) } throws failure
            try {
                repository.refresh(Bengaluru, true)
                fail("Expected refresh to propagate the failure")
            } catch (actual: Exception) {
                assertSame(failure, actual)
            }
            assertEquals(first, repository.observe(Bengaluru).first())
        }
        coVerify(exactly = 1) { dao.save(any<CachedForecast>()) }

        cached.value = requireNotNull(cached.value).copy(updated = 0L)
        coEvery { api.getForecast(any(), any(), any(), any(), any(), any()) } returns
            ForecastResponseDto(Bengaluru.latitude, Bengaluru.longitude, "Asia/Kolkata",
                currentDto = CurrentDto("2026-12-03T11:15", temperature2m = 26.0))
        val refreshed = repository.refresh(Bengaluru, force = false)
        assertEquals(26.0, refreshed.weather.currentWeather.temperature)
        assertEquals(refreshed, repository.observe(Bengaluru).first())
        coVerify(exactly = 2) { dao.save(any<CachedForecast>()) }
    }

    @Test
    fun searchMapsResultsAndDistinguishesEmptyFailureAndCancellation() = runTest {
        val api = mockk<WeatherApiService>()
        val repository = SearchRepositoryImpl(api)
        coEvery { api.searchCities("London", any(), any(), any()) } returns
            GeocodingResponseDto(listOf(CityDto(1, "London", 51.5, -0.1)))
        assertEquals("London", repository.searchCities("London").first().getOrThrow().single().name)
        coEvery { api.searchCities("London", any(), any(), any()) } returns GeocodingResponseDto()
        assertTrue(repository.searchCities("London").first().getOrThrow().isEmpty())
        for (failure in listOf(mockk<HttpException>(), IOException("offline"))) {
            coEvery { api.searchCities("London", any(), any(), any()) } throws failure
            assertSame(failure, repository.searchCities("London").first().exceptionOrNull())
        }
        val cancellation = CancellationException("superseded")
        coEvery { api.searchCities("London", any(), any(), any()) } throws cancellation
        try {
            repository.searchCities("London").first()
            fail("Expected cancellation to propagate")
        } catch (actual: CancellationException) {
            assertSame(cancellation, actual)
        }
    }

    @Test
    fun settingsPersistSelectionsAndRecoverFromInvalidStoredJson() = runTest {
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            temporary.root.resolve("settings.preferences_pb")
        }
        store.edit {
            it[stringPreferencesKey("selected_city")] = "{invalid"
            it[stringPreferencesKey("recent_cities")] = "{}"
        }
        val repository = SettingsRepositoryImpl(store, Json)
        assertNull(repository.dashboardPreferences.first().city)
        assertTrue(repository.dashboardPreferences.first().recents.isEmpty())

        val london = popularCities[2]
        repository.selectCity(london)
        repository.selectCity(Bengaluru)
        repository.selectCity(london)
        repository.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        repository.setWindSpeedUnit(WindSpeedUnit.MPH)
        repository.setTheme("Dark")
        repository.setDemoScenario("SUNNY")

        val reopened = SettingsRepositoryImpl(store, Json)
        val saved = reopened.dashboardPreferences.first()
        assertEquals(london, saved.city)
        assertEquals(listOf(london, Bengaluru), saved.recents)
        assertEquals("Dark", saved.theme)
        assertEquals("SUNNY", saved.demoScenario)
        assertEquals(TemperatureUnit.FAHRENHEIT, reopened.temperatureUnit.first())
        assertEquals(WindSpeedUnit.MPH, reopened.windSpeedUnit.first())
        reopened.clearRecentCities()
        reopened.setDemoScenario(null)
        assertTrue(reopened.dashboardPreferences.first().recents.isEmpty())
        assertNull(reopened.dashboardPreferences.first().demoScenario)
    }
}
