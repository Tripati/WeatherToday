package com.weathertoday.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.weathertoday.app.domain.model.TemperatureUnit
import com.weathertoday.app.domain.model.WindSpeedUnit
import com.weathertoday.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import androidx.datastore.preferences.core.emptyPreferences
import com.weathertoday.app.domain.model.City
import com.weathertoday.app.domain.repository.SavedDashboardPreferences
import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val json: Json
) : SettingsRepository {

    private companion object {
        val CITY = stringPreferencesKey("selected_city")
        val RECENT = stringPreferencesKey("recent_cities")
        val DEMO = stringPreferencesKey("demo_scenario")
        val THEME = stringPreferencesKey("theme")
        val TEMP_UNIT_KEY = stringPreferencesKey("temperature_unit")
        val WIND_UNIT_KEY = stringPreferencesKey("wind_speed_unit")
    }

    private val preferences = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val dashboardPreferences = preferences.map { prefs ->
        SavedDashboardPreferences(
            theme = prefs[THEME] ?: "System",
            demoScenario = prefs[DEMO],
            city = decode<City>(prefs[CITY]),
            recents = decode<List<City>>(prefs[RECENT]).orEmpty()
        )
    }

    override suspend fun selectCity(city: City) {
        dataStore.edit { prefs ->
            prefs[CITY] = json.encodeToString(city)
            val recent = (listOf(city) + decode<List<City>>(prefs[RECENT]).orEmpty())
                .distinctBy(City::coordinates).take(6)
            prefs[RECENT] = json.encodeToString(recent)
        }
    }

    override suspend fun setTheme(theme: String) {
        dataStore.edit { it[THEME] = theme }
    }

    override suspend fun setDemoScenario(scenario: String?) {
        dataStore.edit { if (scenario == null) it.remove(DEMO) else it[DEMO] = scenario }
    }

    override suspend fun clearRecentCities() {
        dataStore.edit { it.remove(RECENT) }
    }

    private inline fun <reified T> decode(value: String?): T? = try {
        value?.let { json.decodeFromString<T>(it) }
    } catch (_: SerializationException) {
        null
    }

    override val temperatureUnit: Flow<TemperatureUnit> = preferences.map { prefs ->
        val value = prefs[TEMP_UNIT_KEY] ?: TemperatureUnit.CELSIUS.name
        try {
            TemperatureUnit.valueOf(value)
        } catch (e: IllegalArgumentException) {
            TemperatureUnit.CELSIUS
        }
    }

    override val windSpeedUnit: Flow<WindSpeedUnit> = preferences.map { prefs ->
        val value = prefs[WIND_UNIT_KEY] ?: WindSpeedUnit.KM_H.name
        try {
            WindSpeedUnit.valueOf(value)
        } catch (e: IllegalArgumentException) {
            WindSpeedUnit.KM_H
        }
    }

    override suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        dataStore.edit { prefs ->
            prefs[TEMP_UNIT_KEY] = unit.name
        }
    }

    override suspend fun setWindSpeedUnit(unit: WindSpeedUnit) {
        dataStore.edit { prefs ->
            prefs[WIND_UNIT_KEY] = unit.name
        }
    }
}
