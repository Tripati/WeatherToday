package com.weathertoday.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.weathertoday.app.data.remote.WeatherApiService
import com.weathertoday.app.data.remote.dto.CurrentDto
import com.weathertoday.app.data.remote.dto.ForecastResponseDto
import com.weathertoday.app.data.remote.dto.GeocodingResponseDto
import com.weathertoday.app.data.repository.WeatherDatabase
import com.weathertoday.app.data.repository.WeatherRepositoryImpl
import com.weathertoday.app.domain.model.Bengaluru
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherPersistenceTest {
    @Test
    fun freshCacheAndFailedRefreshPreserveLastSuccessfulForecast() = runBlocking {
        withDatabase { database ->
            val api = StubWeatherApi()
            val repository = WeatherRepositoryImpl(api, database, Json)
            val initial = repository.refresh(Bengaluru)
            assertEquals(initial, repository.observe(Bengaluru).first())
            assertEquals(initial, repository.refresh(Bengaluru))
            assertEquals(1, api.calls)

            api.unavailable = true
            try {
                repository.refresh(Bengaluru, force = true)
                fail("Expected the forced refresh to report the service error")
            } catch (_: IOException) {
                assertEquals(initial, repository.observe(Bengaluru).first())
            }
        }
    }

    @Test
    fun favouritesUseCoordinatesForDeduplicationAndRemoval() = runBlocking {
        withDatabase { database ->
            val repository = WeatherRepositoryImpl(StubWeatherApi(), database, Json)
            repository.saveFavourite(Bengaluru, true)
            repository.saveFavourite(Bengaluru.copy(id = 123), true)
            val reopenedRepository = WeatherRepositoryImpl(StubWeatherApi(), database, Json)
            assertEquals(listOf(Bengaluru.coordinates), reopenedRepository.favourites.first().map { it.coordinates })
            reopenedRepository.saveFavourite(Bengaluru, false)
            assertTrue(repository.favourites.first().isEmpty())
        }
    }

    private suspend fun withDatabase(test: suspend (WeatherDatabase) -> Unit) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        try {
            test(database)
        } finally {
            database.close()
        }
    }

    private class StubWeatherApi : WeatherApiService {
        var calls = 0
        var unavailable = false

        override suspend fun getForecast(latitude: Double, longitude: Double, current: String,
            hourly: String, daily: String, timezone: String): ForecastResponseDto {
            calls++
            if (unavailable) throw IOException("Test network failure")
            return ForecastResponseDto(latitude, longitude, "Asia/Kolkata",
                currentDto = CurrentDto("2026-12-03T10:15", temperature2m = 25.0))
        }

        override suspend fun searchCities(name: String, count: Int, language: String, format: String) =
            GeocodingResponseDto()
    }
}
