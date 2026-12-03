package com.weathertoday.app.domain.model

data class Condition(val label: String, val symbol: String, val start: Long, val end: Long)
fun condition(code: Int?, day: Boolean = true): Condition = when (code) {
    0 -> if (day) Condition("Clear sky", "☀", 0xFF164C84, 0xFF247391)
        else Condition("Clear night", "☾", 0xFF151D40, 0xFF3D376E)
    1, 2 -> Condition("Partly cloudy", "⛅", 0xFF204F77, 0xFF3C687D)
    3 -> Condition("Overcast", "☁", 0xFF31405D, 0xFF526687)
    45, 48 -> Condition("Fog", "≋", 0xFF364A5B, 0xFF566C76)
    51, 53, 55, 56, 57 -> Condition("Drizzle", "☂", 0xFF1B405D, 0xFF35677B)
    61, 63, 65, 66, 67, 80, 81, 82 -> Condition("Rain", "☂", 0xFF173956, 0xFF286978)
    71, 73, 75, 77, 85, 86 -> Condition("Snow", "❄", 0xFF294367, 0xFF4A6A8C)
    95, 96, 99 -> Condition("Thunderstorm", "ϟ", 0xFF30284D, 0xFF4D4077)
    else -> Condition("Conditions unavailable", "—", 0xFF263B55, 0xFF3E566D)
}

fun TemperatureUnit.convert(celsius: Double?): Double? =
    celsius?.let { if (this == TemperatureUnit.FAHRENHEIT) it * 1.8 + 32 else it }

fun WindSpeedUnit.convert(kph: Double): Double = if (this == WindSpeedUnit.MPH) kph * 0.621371 else kph

fun unitLabel(unit: TemperatureUnit): String = if (unit == TemperatureUnit.FAHRENHEIT) "°F" else "°C"
