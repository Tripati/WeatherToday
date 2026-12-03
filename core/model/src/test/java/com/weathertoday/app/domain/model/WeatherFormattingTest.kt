package com.weathertoday.app.domain.model

import org.junit.Assert.*
import org.junit.Test

class WeatherFormattingTest {
    @Test
    fun temperaturesConvertWithoutInventingMissingValues() {
        assertEquals(32.0, TemperatureUnit.FAHRENHEIT.convert(0.0)!!, 0.001)
        assertEquals(-40.0, TemperatureUnit.FAHRENHEIT.convert(-40.0)!!, 0.001)
        assertNull(TemperatureUnit.CELSIUS.convert(null))
    }

    @Test
    fun windSpeedConvertsToMilesPerHour() {
        assertEquals(62.1371, WindSpeedUnit.MPH.convert(100.0), 0.0001)
        assertEquals(100.0, WindSpeedUnit.KM_H.convert(100.0), 0.0001)
    }

    @Test
    fun distinguishesClearNightSnowAndUnknownConditions() {
        assertEquals("Clear night", condition(0, day = false).label)
        assertEquals("Snow", condition(86).label)
        assertEquals("Thunderstorm", condition(99).label)
        assertEquals("Conditions unavailable", condition(null).label)
    }
}
