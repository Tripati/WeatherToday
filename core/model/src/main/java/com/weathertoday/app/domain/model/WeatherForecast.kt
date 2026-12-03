package com.weathertoday.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class WeatherForecast(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val currentWeather: CurrentWeather,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>
)

@Serializable
data class CurrentWeather(
    val time: String,
    val temperature: Double?,
    val humidity: Int?,
    val apparentTemperature: Double?,
    val weatherCode: Int?,
    val windSpeed: Double?,
    val windDirection: Int? = null,
    val pressure: Double? = null,
    val cloudCover: Int? = null,
    val isDay: Boolean = true
)

@Serializable
data class HourlyForecast(
    val time: String,
    val temperature: Double?,
    val precipitationProbability: Int?,
    val weatherCode: Int?,
    val uvIndex: Double? = null
)

@Serializable
data class DailyForecast(
    val date: String,
    val weatherCode: Int?,
    val maxTemperature: Double?,
    val minTemperature: Double?,
    val precipitationProbabilityMax: Int?,
    val sunrise: String? = null,
    val sunset: String? = null
)

data class ForecastSnapshot(val weather: WeatherForecast, val updated: Long)

const val REFRESH_WINDOW_MS = 30 * 60 * 1000L
const val STALE_WINDOW_MS = 24 * 60 * 60 * 1000L
