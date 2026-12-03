package com.weathertoday.app.domain.repository

import com.weathertoday.app.domain.model.TemperatureUnit
import com.weathertoday.app.domain.model.WindSpeedUnit
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val temperatureUnit: Flow<TemperatureUnit>
    val windSpeedUnit: Flow<WindSpeedUnit>
    suspend fun setTemperatureUnit(unit: TemperatureUnit)
    suspend fun setWindSpeedUnit(unit: WindSpeedUnit)
}
