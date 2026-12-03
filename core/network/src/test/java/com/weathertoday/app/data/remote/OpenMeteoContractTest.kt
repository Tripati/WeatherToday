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
    fun geocodingAcceptsOmittedMetadataAndEmptyResults() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("""
                {"results":[
                    {"id":1,"name":"London","latitude":51.5,"longitude":-0.1},
                    {"id":2,"name":"London","latitude":42.9,"longitude":-81.2,"admin1":"Ontario","country":"Canada"}
                ]}
            """.trimIndent()))
            server.enqueue(MockResponse().setBody("{}"))
            val json = Json { ignoreUnknownKeys = true }
            val api = Retrofit.Builder().baseUrl(server.url("/"))
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build().create(WeatherApiService::class.java)

            val cities = api.searchCities("London").results.orEmpty()
            assertEquals(2, cities.size)
            assertNull(cities[0].country)
            assertNull(cities[0].adminRegion)
            assertEquals("Ontario", cities[1].adminRegion)
            assertEquals("Canada", cities[1].country)
            assertTrue(api.searchCities("Unknown").results.isNullOrEmpty())
        }
    }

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
