@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.weathertoday.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.weathertoday.app.data.repository.DemoScenario
import com.weathertoday.app.domain.model.*
import com.weathertoday.app.ui.search.CityItem
import java.time.*
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import androidx.compose.ui.tooling.preview.Preview
import com.weathertoday.app.data.repository.demoForecast
import com.weathertoday.app.ui.theme.WeatherTodayTheme

private val tabs = linkedMapOf("Home" to "⌂", "Search" to "⌕", "Favourites" to "☆", "Settings" to "⚙")

@Composable
fun WeatherTodayApp(model: DashboardViewModel, locate: () -> Unit, notice: String?,
    locationSettings: Boolean, cancelLocation: () -> Unit, openSettings: () -> Unit) {
    val navigation = rememberNavController()
    val route = navigation.currentBackStackEntryAsState().value?.destination?.route
    val weather by model.state.collectAsStateWithLifecycle()
    val prefs by model.preferences.collectAsStateWithLifecycle()
    val favourites by model.favourites.collectAsStateWithLifecycle()
    val temperatures by model.settings.temperatureUnit.collectAsStateWithLifecycle(TemperatureUnit.CELSIUS)
    val preferenceError by model.preferenceError.collectAsStateWithLifecycle()
    val wind by model.settings.windSpeedUnit.collectAsStateWithLifecycle(WindSpeedUnit.KM_H)
    fun tab(name: String) = navigation.navigate(name) {
        popUpTo(navigation.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun select(city: City) {
        cancelLocation()
        model.select(city)
        tab("Home")
    }

    Scaffold(bottomBar = {
        NavigationBar {
            tabs.forEach { (name, symbol) ->
                NavigationBarItem(selected = route == name || (name == "Home" && route == "Forecast"),
                    onClick = { tab(name) }, icon = { Text(symbol, fontSize = 23.sp) },
                    label = { Text(name) })
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            preferenceError?.let { Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.error) }
            if (prefs.demo != null) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Text("Demo Mode · ${prefs.demo?.label}", Modifier.fillMaxWidth().padding(10.dp))
                }
            }
            NavHost(navigation, startDestination = "Home", modifier = Modifier.weight(1f)) {
                composable("Home") {
                    Dashboard(weather, temperatures, wind, prefs.demo != null,
                        favourites.any { it.coordinates == weather.city.coordinates },
                        { model.refresh() }, { tab("Search") }, locate, notice, locationSettings, openSettings,
                        { model.favourite(weather.city, favourites.none { it.coordinates == weather.city.coordinates }) },
                        { navigation.navigate("Forecast") })
                }
                composable("Forecast") {
                    ForecastDetail(weather.snapshot?.weather, temperatures) { navigation.popBackStack() }
                }
                composable("Search") {
                    val query by model.query.collectAsStateWithLifecycle()
                    val results by model.results.collectAsStateWithLifecycle()
                    SearchDestination(query, results, prefs.recent, model::query, model::retrySearch, ::select)
                }
                composable("Favourites") {
                    val snapshots by model.favouriteWeather.collectAsStateWithLifecycle()
                    LaunchedEffect(favourites) { model.refreshFavourites(force = false) }
                    LazyColumn(Modifier.fillMaxSize().widthIn(max = 780.dp), contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Text("Favourites", style = MaterialTheme.typography.headlineLarge)
                            TextButton(onClick = { model.refreshFavourites() }) { Text("Refresh forecasts") }
                        }
                        if (favourites.isEmpty()) item {
                            Panel {
                                Text("Keep your cities close", style = MaterialTheme.typography.titleLarge)
                                Text("Save a city from its weather dashboard.")
                                Button(onClick = { tab("Search") }) { Text("Find a city") }
                            }
                        }
                        items(favourites, key = { it.coordinates }) { city ->
                            Panel {
                                val snapshot = snapshots[city.coordinates]
                                Text(city.name, style = MaterialTheme.typography.titleLarge)
                                if (snapshot != null) {
                                    val current = snapshot.weather.currentWeather
                                    val daily = snapshot.weather.dailyForecast.firstOrNull()
                                    val condition = condition(current.weatherCode, current.isDay)
                                    Text("${condition.symbol}  ${temperature(current.temperature, temperatures)} · ${condition.label}")
                                    Text("${cityTime(snapshot.weather, prefs.demo != null)} · H ${temperature(daily?.maxTemperature, temperatures)}  L ${temperature(daily?.minTemperature, temperatures)}")
                                }
                                Row {
                                    TextButton(onClick = { select(city) }) { Text("View weather") }
                                    TextButton(onClick = { model.favourite(city, false) }) { Text("Remove") }
                                }
                            }
                        }
                    }
                }
                composable("Settings") { SettingsDestination(model, prefs, temperatures, wind) }
            }
        }
    }
}

@Composable
private fun Dashboard(state: DashboardState, unit: TemperatureUnit, wind: WindSpeedUnit, demo: Boolean,
    saved: Boolean, refresh: () -> Unit, search: () -> Unit, locate: () -> Unit, notice: String?,
    locationSettings: Boolean, openSettings: () -> Unit, favourite: () -> Unit, details: () -> Unit) {
    PullToRefreshBox(isRefreshing = state.loading && state.snapshot != null, onRefresh = refresh,
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 820.dp).fillMaxWidth(),
            contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Text("WeatherToday", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text(state.city.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
                if (state.defaultCity) Text("Default city", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = search) { Text("Change city") }
                    if (!demo) TextButton(onClick = locate) { Text("Use location") }
                    if (!state.city.deviceLocation) TextButton(onClick = favourite) { Text(if (saved) "★ Saved" else "☆ Save") }
                }
                if (!demo) notice?.let { Text(it) }
                if (!demo && locationSettings) TextButton(onClick = openSettings) { Text("Open app settings") }
            }
            val snapshot = state.snapshot
            if (state.offline || state.error) item {
                Panel {
                    Text(when {
                        state.offline && snapshot != null -> "Offline · cached forecast"
                        state.offline -> "Offline · forecast unavailable"
                        snapshot != null -> "Refresh failed · showing last update"
                        else -> "Weather is temporarily unavailable"
                    }, style = MaterialTheme.typography.titleMedium)
                    if (snapshot != null && (demo || System.currentTimeMillis() - snapshot.updated >= STALE_WINDOW_MS)) {
                        Text("This forecast is out of date.")
                    }
                    TextButton(onClick = refresh) { Text("Retry") }
                }
            }
            if (snapshot == null && state.loading) item {
                Panel {
                    Text("Loading weather")
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    repeat(3) { Spacer(Modifier.fillMaxWidth().height(34.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))) }
                }
            }
            if (snapshot != null) {
                val weather = snapshot.weather
                val current = weather.currentWeather
                val today = weather.dailyForecast.firstOrNull()
                val hourly = weather.hourlyForecast.firstOrNull()
                item {
                    WeatherHeroCard(weather, unit, demo)
                    val lastUpdated = Instant.ofEpochMilli(snapshot.updated).atZone(zone(weather)).format(clockFormat)
                    Text("Updated $lastUpdated local time", Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.bodySmall)
                }
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Next 24 hours", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = details) { Text("Forecast charts") }
                    }
                    if (weather.hourlyForecast.isEmpty()) Text("Hourly forecast unavailable")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(weather.hourlyForecast) { hour ->
                            HourlyForecastCard(hour, unit, hour == hourly)
                        }
                    }
                }
                item { Text("Seven-day forecast", style = MaterialTheme.typography.titleLarge) }
                items(weather.dailyForecast) { day -> DailyForecastItem(day, weather.dailyForecast, unit) }
                item { Text("Weather insights", style = MaterialTheme.typography.titleLarge) }
                val metrics = listOf(
                    "Humidity" to current.humidity?.let { "$it%" },
                    "Wind" to current.windSpeed?.let {
                        val speed = wind.convert(it)
                        "${speed.roundToInt()} ${if (wind == WindSpeedUnit.MPH) "mph" else "km/h"}" +
                            (current.windDirection?.let { angle -> " · $angle°" } ?: "")
                    },
                    "UV index" to hourly?.uvIndex?.toString(),
                    "Pressure" to current.pressure?.let { "${it.roundToInt()} hPa" },
                    "Cloud cover" to current.cloudCover?.let { "$it%" },
                    "Precipitation chance" to hourly?.precipitationProbability?.let { "$it%" },
                    "Sunrise" to today?.sunrise?.takeLast(5),
                    "Sunset" to today?.sunset?.takeLast(5)
                )
                items(metrics.chunked(2)) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (name, value) ->
                            Panel(Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.labelLarge)
                                Text(value ?: "Unavailable", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherHeroCard(weather: WeatherForecast, unit: TemperatureUnit, demo: Boolean) {
    val current = weather.currentWeather
    val condition = condition(current.weatherCode, current.isDay)
    val today = weather.dailyForecast.firstOrNull()
    Column(Modifier.fillMaxWidth().background(
        Brush.linearGradient(listOf(Color(condition.start), Color(condition.end))), RoundedCornerShape(30.dp)
    ).padding(22.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(cityTime(weather, demo), color = Color.White)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text(temperature(current.temperature, unit), color = Color.White, fontSize = 58.sp,
                fontWeight = FontWeight.Light, modifier = Modifier.weight(1f))
            Text(condition.symbol, fontSize = 66.sp, color = Color(0xFFFFE3A8),
                modifier = Modifier.semantics { contentDescription = condition.label })
        }
        Text(condition.label, color = Color.White, style = MaterialTheme.typography.titleLarge)
        Text("Feels like ${temperature(current.apparentTemperature, unit)}", color = Color.White)
        Text("High ${temperature(today?.maxTemperature, unit)}  ·  Low ${temperature(today?.minTemperature, unit)}",
            color = Color.White)
    }
}

@Composable
private fun HourlyForecastCard(hour: HourlyForecast, unit: TemperatureUnit, now: Boolean) {
    val condition = condition(hour.weatherCode)
    Surface(shape = RoundedCornerShape(20.dp), color = if (now) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.widthIn(min = 74.dp).padding(11.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(if (now) "Now" else hour.time.takeLast(5))
            Text(condition.symbol, Modifier.semantics { contentDescription = condition.label }, fontSize = 22.sp)
            Text(temperature(hour.temperature, unit), fontWeight = FontWeight.SemiBold)
            Text(hour.precipitationProbability?.let { "$it%" } ?: "—")
        }
    }
}

@Composable
private fun DailyForecastItem(day: DailyForecast, days: List<DailyForecast>, unit: TemperatureUnit) {
    val condition = condition(day.weatherCode)
    Panel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("EEE, d MMM")))
            Text("${condition.symbol} ${condition.label}")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(temperature(day.minTemperature, unit))
            Text(day.precipitationProbabilityMax?.let { "$it% rain" } ?: "Rain chance unavailable")
            Text(temperature(day.maxTemperature, unit))
        }
        val low = days.mapNotNull { it.minTemperature }.minOrNull()
        val high = days.mapNotNull { it.maxTemperature }.maxOrNull()
        val start = day.minTemperature
        val end = day.maxTemperature
        if (low != null && high != null && start != null && end != null) {
            val span = (high - low).coerceAtLeast(1.0)
            val accent = MaterialTheme.colorScheme.primary
            val track = MaterialTheme.colorScheme.outlineVariant
            Canvas(Modifier.fillMaxWidth().height(5.dp)) {
                drawLine(track, Offset(0f, center.y), Offset(size.width, center.y), size.height)
                drawLine(accent, Offset(((start-low)/span).toFloat()*size.width, center.y),
                    Offset(((end-low)/span).toFloat()*size.width, center.y), size.height)
            }
        }
    }
}

@Composable
private fun ForecastDetail(weather: WeatherForecast?, unit: TemperatureUnit, back: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            TextButton(onClick = back) { Text("Back to weather") }
            Text("Forecast trends", style = MaterialTheme.typography.headlineLarge)
        }
        if (weather != null) {
            item { WeatherTrendChart("Hourly temperature", listOf(weather.hourlyForecast.map { unit.convert(it.temperature) }), unitLabel(unit)) }
            item { WeatherTrendChart("Seven-day highs and lows",
                listOf(weather.dailyForecast.map { unit.convert(it.maxTemperature) },
                    weather.dailyForecast.map { unit.convert(it.minTemperature) }), unitLabel(unit)) }
            item { WeatherTrendChart("Precipitation probability",
                listOf(weather.hourlyForecast.map { it.precipitationProbability?.toDouble() }), "%") }
            items(weather.dailyForecast) { DailyForecastItem(it, weather.dailyForecast, unit) }
        } else item { Text("Forecast unavailable") }
    }
}

@Composable
private fun WeatherTrendChart(title: String, series: List<List<Double?>>, suffix: String) {
    Panel {
        Text(title, style = MaterialTheme.typography.titleMedium)
        val values = series.flatten().filterNotNull()
        val low = if (suffix == "%") 0.0 else values.minOrNull()
        val high = if (suffix == "%") 100.0 else values.maxOrNull()
        if (low == null || high == null || values.isEmpty()) {
            Text("Data unavailable")
        } else {
            val colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
            Text("${low.roundToInt()}$suffix – ${high.roundToInt()}$suffix")
            Canvas(Modifier.fillMaxWidth().height(108.dp).semantics {
                contentDescription = series.mapIndexed { index, row ->
                    val label = if (series.size == 1) title else if (index == 0) "Highs" else "Lows"
                    "$label: " + row.joinToString { it?.let { value -> "${value.roundToInt()}$suffix" } ?: "unavailable" }
                }.joinToString(". ")
            }) {
                val span = (high-low).coerceAtLeast(1.0)
                series.forEachIndexed { row, points ->
                    fun point(index: Int, value: Double) = Offset(
                        size.width * index / (points.size - 1).coerceAtLeast(1),
                        size.height * (1 - (value-low)/span).toFloat()
                    )
                    points.forEachIndexed { index, value ->
                        if (value != null) {
                            drawCircle(colors[row], 3.dp.toPx(), point(index, value))
                            points.getOrNull(index - 1)?.let {
                                drawLine(colors[row], point(index - 1, it), point(index, value), 2.dp.toPx())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchDestination(query: String, state: SearchUiState, recent: List<City>,
    change: (String) -> Unit, retry: () -> Unit, select: (City) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Find a city", style = MaterialTheme.typography.headlineLarge)
            OutlinedTextField(query, change, Modifier.fillMaxWidth().padding(top = 12.dp),
                singleLine = true, label = { Text("City or postal code") },
                trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { change("") }) { Text("Clear") } })
        }
        when (state) {
            SearchUiState.Idle -> {
                if (query.isNotEmpty()) item { Text("Enter at least three characters") }
                if (recent.isNotEmpty()) {
                    item { Text("Recent searches", style = MaterialTheme.typography.titleMedium) }
                    items(recent) { CityItem(it) { select(it) } }
                }
                item { Text("Popular cities", style = MaterialTheme.typography.titleMedium) }
                items(popularCities) { CityItem(it) { select(it) } }
            }
            SearchUiState.Loading -> item {
                LinearProgressIndicator(Modifier.fillMaxWidth().semantics {
                    contentDescription = "Searching for cities"
                })
            }
            is SearchUiState.Error -> item { Panel { Text(state.message); Button(onClick = retry) { Text("Retry") } } }
            is SearchUiState.Results -> {
                if (state.cities.isEmpty()) item { Panel { Text("No cities found") } }
                items(state.cities, key = { it.coordinates }) { CityItem(it) { select(it) } }
            }
        }
    }
}

@Composable
private fun SettingsDestination(model: DashboardViewModel, prefs: DashboardPreferences,
    unit: TemperatureUnit, wind: WindSpeedUnit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Settings", style = MaterialTheme.typography.headlineLarge) }
        item { Panel {
            Text("Temperature")
            Choice("Celsius", unit == TemperatureUnit.CELSIUS) { model.temperature(TemperatureUnit.CELSIUS) }
            Choice("Fahrenheit", unit == TemperatureUnit.FAHRENHEIT) { model.temperature(TemperatureUnit.FAHRENHEIT) }
            Text("Wind speed")
            Choice("Kilometres per hour", wind == WindSpeedUnit.KM_H) { model.wind(WindSpeedUnit.KM_H) }
            Choice("Miles per hour", wind == WindSpeedUnit.MPH) { model.wind(WindSpeedUnit.MPH) }
        } }
        item { Panel {
            Text("Appearance")
            listOf("System", "Light", "Dark").forEach { theme ->
                Choice(theme, prefs.theme == theme) { model.theme(theme) }
            }
        } }
        item { Panel {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Demo mode")
                Switch(prefs.demo != null, { model.demo(if (it) DemoScenario.SUNNY else null) },
                    modifier = Modifier.semantics { contentDescription = "Demo mode" })
            }
            if (prefs.demo != null) DemoScenario.entries.forEach { scenario ->
                Choice(scenario.label, prefs.demo == scenario) { model.demo(scenario) }
            }
        } }
        item { Panel {
            Text("Privacy")
            Text("City choices, recents and favourites are kept on this device. Coordinates and search terms are sent to Open-Meteo to retrieve forecasts. Device location is held in memory.")
            TextButton(onClick = { model.clearRecent() }) { Text("Clear recent searches") }
            Text("About WeatherToday · ${BuildConfig.VERSION_NAME}")
            Text("Weather and geocoding data by Open-Meteo · open-meteo.com · CC BY 4.0")
        } }
    }
}

@Composable
private fun Choice(label: String, checked: Boolean, choose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(checked, choose, Modifier.semantics { contentDescription = label })
        Text(label)
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp), content = content)
    }
}

private val clockFormat = DateTimeFormatter.ofPattern("EEE, d MMM · HH:mm")
private fun zone(weather: WeatherForecast) = runCatching { ZoneId.of(weather.timezone) }.getOrDefault(ZoneOffset.UTC)
private fun cityTime(weather: WeatherForecast, demo: Boolean): String =
    if (demo) LocalDateTime.parse(weather.currentWeather.time).format(clockFormat)
    else ZonedDateTime.now(zone(weather)).format(clockFormat)
private fun temperature(value: Double?, unit: TemperatureUnit) =
    unit.convert(value)?.let { "${it.roundToInt()}${unitLabel(unit)}" } ?: "—"


@Preview
@Composable
private fun ClearWeatherPreview() {
    WeatherTodayTheme {
        WeatherHeroCard(demoForecast(Bengaluru, DemoScenario.SUNNY).weather, TemperatureUnit.CELSIUS, true)
    }
}

@Preview
@Composable
private fun StormWeatherPreview() {
    WeatherTodayTheme(darkTheme = true) {
        WeatherHeroCard(demoForecast(Bengaluru, DemoScenario.STORM).weather, TemperatureUnit.CELSIUS, true)
    }
}
