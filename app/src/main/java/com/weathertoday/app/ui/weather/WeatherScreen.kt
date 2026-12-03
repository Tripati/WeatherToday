package com.weathertoday.app.ui.weather

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.weathertoday.app.domain.model.DailyForecast
import com.weathertoday.app.domain.model.HourlyForecast
import com.weathertoday.app.domain.model.WeatherForecast

@Composable
fun WeatherScreen(
    uiState: WeatherUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (uiState) {
            is WeatherUiState.Loading -> {
                CircularProgressIndicator()
            }
            is WeatherUiState.Error -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                    Text(text = "Error: ${uiState.message}", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }
            is WeatherUiState.Success -> {
                WeatherContent(weather = uiState.weather, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun WeatherContent(
    weather: WeatherForecast,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Current Weather Header
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Current Weather", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "${weather.currentWeather.temperature}°C", style = MaterialTheme.typography.displayLarge)
                    Text(text = "Feels like ${weather.currentWeather.apparentTemperature}°C", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Humidity: ${weather.currentWeather.humidity}% | Wind: ${weather.currentWeather.windSpeed} km/h", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Hourly Forecast Strip
        item {
            Text(text = "Hourly Forecast (Next 24 Hours)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(weather.hourlyForecast) { hourly ->
                    HourlyItem(hourly = hourly)
                }
            }
        }

        // 7-Day Forecast List
        item {
            Text(text = "7-Day Forecast", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
        }
        items(weather.dailyForecast) { daily ->
            DailyItem(daily = daily)
        }
    }
}

@Composable
fun HourlyItem(hourly: HourlyForecast) {
    Card(modifier = Modifier.width(80.dp)) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = hourly.time.takeLast(5), style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "${hourly.temperature}°", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "${hourly.precipitationProbability}%", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DailyItem(daily: DailyForecast) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = daily.date, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Min: ${daily.minTemperature}°", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Max: ${daily.maxTemperature}°", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
