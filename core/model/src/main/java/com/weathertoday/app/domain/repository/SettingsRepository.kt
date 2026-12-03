package com.weathertoday.app.domain.repository

import com.weathertoday.app.domain.model.TemperatureUnit
import com.weathertoday.app.domain.model.WindSpeedUnit
import kotlinx.coroutines.flow.Flow
import com.weathertoday.app.domain.model.City

data class SavedDashboardPreferences(
    val theme: String = "System",
    val demoScenario: String? = null,
    val city: City? = null,
    val recents: List<City> = emptyList()
)

interface SettingsRepository {
    val dashboardPreferences: Flow<SavedDashboardPreferences>
    suspend fun selectCity(city: City)
    suspend fun setTheme(theme: String)
    suspend fun setDemoScenario(scenario: String?)
    suspend fun clearRecentCities()

    val temperatureUnit: Flow<TemperatureUnit>
    val windSpeedUnit: Flow<WindSpeedUnit>
    suspend fun setTemperatureUnit(unit: TemperatureUnit)
    suspend fun setWindSpeedUnit(unit: WindSpeedUnit)
}
