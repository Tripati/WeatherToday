package com.weathertoday.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForecastResponseDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    @SerialName("current") val currentDto: CurrentDto? = null,
    @SerialName("hourly") val hourlyDto: HourlyDto? = null,
    @SerialName("daily") val dailyDto: DailyDto? = null
)

@Serializable
data class CurrentDto(
    val time: String,
    @SerialName("temperature_2m") val temperature2m: Double? = null,
    @SerialName("relative_humidity_2m") val relativeHumidity2m: Int? = null,
    @SerialName("apparent_temperature") val apparentTemperature: Double? = null,
    @SerialName("weather_code") val weatherCode: Int? = null,
    @SerialName("wind_speed_10m") val windSpeed10m: Double? = null,
    @SerialName("wind_direction_10m") val windDirection: Int? = null,
    @SerialName("surface_pressure") val pressure: Double? = null,
    @SerialName("cloud_cover") val cloudCover: Int? = null,
    @SerialName("is_day") val isDay: Int? = null
)

@Serializable
data class HourlyDto(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature2m: List<Double?>? = null,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int?>? = null,
    @SerialName("uv_index") val uvIndex: List<Double?>? = null,
    @SerialName("weather_code") val weatherCode: List<Int?>? = null
)

@Serializable
data class DailyDto(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int?>? = null,
    @SerialName("temperature_2m_max") val temperature2mMax: List<Double?>? = null,
    @SerialName("temperature_2m_min") val temperature2mMin: List<Double?>? = null,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>? = null,
    val sunrise: List<String?>? = null,
    val sunset: List<String?>? = null
)
