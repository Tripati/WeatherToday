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

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private companion object {
        val TEMP_UNIT_KEY = stringPreferencesKey("temperature_unit")
        val WIND_UNIT_KEY = stringPreferencesKey("wind_speed_unit")
    }

    override val temperatureUnit: Flow<TemperatureUnit> = dataStore.data.map { prefs ->
        val value = prefs[TEMP_UNIT_KEY] ?: TemperatureUnit.CELSIUS.name
        try {
            TemperatureUnit.valueOf(value)
        } catch (e: IllegalArgumentException) {
            TemperatureUnit.CELSIUS
        }
    }

    override val windSpeedUnit: Flow<WindSpeedUnit> = dataStore.data.map { prefs ->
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
