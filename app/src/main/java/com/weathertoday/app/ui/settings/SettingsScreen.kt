package com.weathertoday.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.weathertoday.app.domain.model.TemperatureUnit
import com.weathertoday.app.domain.model.WindSpeedUnit

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onTemperatureUnitChanged: (TemperatureUnit) -> Unit,
    onWindSpeedUnitChanged: (WindSpeedUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)

        // Temperature Unit Section
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Temperature Unit", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                TemperatureUnit.entries.forEach { unit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (uiState.temperatureUnit == unit),
                                onClick = { onTemperatureUnitChanged(unit) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (uiState.temperatureUnit == unit),
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (unit) {
                                TemperatureUnit.CELSIUS -> "Celsius (°C)"
                                TemperatureUnit.FAHRENHEIT -> "Fahrenheit (°F)"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        // Wind Speed Unit Section
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Wind Speed Unit", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                WindSpeedUnit.entries.forEach { unit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (uiState.windSpeedUnit == unit),
                                onClick = { onWindSpeedUnitChanged(unit) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (uiState.windSpeedUnit == unit),
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (unit) {
                                WindSpeedUnit.KM_H -> "Kilometers per hour (km/h)"
                                WindSpeedUnit.MPH -> "Miles per hour (mph)"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        // Open-Meteo Attribution Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "About WeatherToday", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Weather data provided by Open-Meteo (https://open-meteo.com) under CC BY 4.0 license.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
