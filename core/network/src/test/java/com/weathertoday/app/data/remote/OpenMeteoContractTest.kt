package com.weathertoday.app.data.remote

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class OpenMeteoContractTest {
    @Test
    fun forecastPreservesMissingAndNullMeasurements() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""
                {
                  "latitude": 12.97,
                  "longitude": 77.59,
                  "timezone": "Asia/Kolkata",
                  "current": {"time": "2026-12-03T10:15", "temperature_2m": 25.5},
                  "hourly": {"time": ["2026-12-03T10:00"], "temperature_2m": [null]}
                }
            """.trimIndent()))
            val api = Retrofit.Builder().baseUrl(server.url("/"))
                .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
                .build().create(WeatherApiService::class.java)

            val forecast = api.getForecast(12.97, 77.59)

            assertEquals("Asia/Kolkata", forecast.timezone)
            assertEquals(25.5, forecast.currentDto?.temperature2m)
            assertNull(forecast.currentDto?.windDirection)
            assertEquals(listOf(null), forecast.hourlyDto?.temperature2m)
            assertNull(forecast.dailyDto)
            val request = server.takeRequest().requestUrl!!
            assertEquals("/v1/forecast", request.encodedPath)
            assertEquals("auto", request.queryParameter("timezone"))
        }
    }
}
