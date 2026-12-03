# Low-Level Design (LLD): WeatherToday

| Metadata Field | Value |
| --- | --- |
| **Author** | Senior Android Architect |
| **Status** | Proposed & Ready for Review |

---

## 1. Package & Layer Structure

Each module follows a strict package layout:
- `data/`: Remote API services, Room entities/DAOs, and repository implementations.
- `domain/`: Immutable domain models, repository interfaces, and use cases.
- `ui/`: Jetpack Compose screens, ViewModels, and UI state definitions.

---

## 2. Core Repository Interfaces

```kotlin
interface WeatherRepository {
    suspend fun getForecast(latitude: Double, longitude: Double, forceRefresh: Boolean): Flow<Resource<WeatherForecast>>
    suspend fun searchCities(query: String): Flow<Resource<List<City>>>
    suspend fun getFavoriteCities(): Flow<List<City>>
    suspend fun toggleFavorite(city: City)
}

interface SettingsRepository {
    val temperatureUnit: Flow<TemperatureUnit>
    val windSpeedUnit: Flow<WindSpeedUnit>
    suspend fun setTemperatureUnit(unit: TemperatureUnit)
    suspend fun setWindSpeedUnit(unit: WindSpeedUnit)
}
```

---

## 3. Use Cases

- **`GetForecastUseCase`**: Coordinates fetching weather from `WeatherRepository`, applies user temperature/wind unit preferences from `SettingsRepository`, and handles offline cache fallback.
- **`SearchCityUseCase`**: Invokes geocoding repository with debounced query strings.
- **`ManageFavoritesUseCase`**: Adds or removes cities from the user's pinned favorites list.

---

## 4. UI State & ViewModels

ViewModels expose state via `StateFlow<UiState>` following UDF principles:

```kotlin
sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(
        val weather: WeatherForecast,
        val isOffline: Boolean = false,
        val lastUpdated: Long = 0L
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel @Inject constructor(
    private val getForecastUseCase: GetForecastUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun refreshWeather(lat: Double, lon: Double) { ... }
}
```

---

## 5. Navigation Compose Graph

Managed via Navigation Compose with type-safe route definitions:
- `Route.Weather`: Displays current weather, hourly strip, and 7-day forecast.
- `Route.Search`: City search view with query input and results list.
- `Route.Favorites`: Pinned cities management.
- `Route.Settings`: Unit toggles (°C/°F, km/h/mph) and Open-Meteo CC BY 4.0 attribution.

## Current implementation

`DashboardViewModel` coordinates selected city, saved forecasts, connectivity, favourites, demo scenario and search. It exposes read-only flows that Compose collects with lifecycle awareness. The app recreates navigation state through Navigation Compose and restores the explicitly selected city through DataStore.

The weather repository holds a fixed set of coordinate-keyed refresh locks. A pending request reuses a successful refresh completed while it was waiting. Automatic refresh reuses data younger than 30 minutes. Returning to the foreground rechecks freshness when online. Offline forecasts older than 24 hours show an out-of-date warning. The timestamp reflects retrieval and is written only after a successful response.

The settings repository owns DataStore keys and serialization for the selected city, recents, units, theme, and demo selection. Invalid city or recent payloads fall back independently. Recent selections are merged inside the DataStore transaction. The ViewModel accepts a connectivity abstraction and invalidates pending device-location results when the user makes a newer city selection.
