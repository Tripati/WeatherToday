package com.weathertoday.app.data.repository

import com.weathertoday.app.domain.model.*
import java.time.LocalDateTime

enum class DemoScenario(val label: String, val cityIndex: Int, val code: Int) {
    SUNNY("Sunny Bengaluru", 0, 0),
    RAIN("Rainy Mumbai", 1, 63),
    CLOUD("Cloudy London", 2, 3),
    SNOW("Snowy New York", 3, 73),
    STORM("Thunderstorm", 0, 95),
    NIGHT("Clear night", 0, 0),
    EMPTY("Empty search results", 0, 0),
    ERROR("Network error", 0, 0),
    OFFLINE("Offline cached weather", 0, 2)
}

fun demoForecast(city: City, scenario: DemoScenario): ForecastSnapshot {
    val hour = LocalDateTime.of(2026, 12, 3, if (scenario == DemoScenario.NIGHT) 21 else 10, 0)
    val temp = listOf(27.0, 25.0, 12.0, -3.0)[scenario.cityIndex]
    val zone = listOf("Asia/Kolkata", "Asia/Kolkata", "Europe/London", "America/New_York")[scenario.cityIndex]
    val rain = if (scenario.code >= 50) 85 else 10
    return ForecastSnapshot(
        WeatherForecast(city.latitude, city.longitude, zone,
            CurrentWeather(hour.toString(), temp, 68, temp - 1, scenario.code, 14.0,
                225, 1012.0, if (scenario.code == 0) 5 else 88, scenario != DemoScenario.NIGHT),
            List(24) { i ->
                HourlyForecast(hour.plusHours(i.toLong()).toString(), temp + (i % 8 - 4),
                    rain, scenario.code, 3.0)
            },
            List(7) { i ->
                val date = hour.toLocalDate().plusDays(i.toLong())
                DailyForecast(date.toString(), scenario.code, temp + 4 + i % 3, temp - 6, rain,
                    "${date}T06:42", "${date}T17:58")
            }),
        1796292000000L
    )
}
