# WeatherToday Jira Backlog & Issue Mapping (Project WTH)

This document maps the project's Functional Requirements (FR-01 through FR-07) and core infrastructure tasks to their official Jira issue keys in project **WTH**, incorporating precise Open-Meteo API field mapping, Room offline caching rules, and AGENTS.md testing standards.

## Epic
| Jira Key | Issue Type | Title / Summary | BRD Reference |
| --- | --- | --- | --- |
| **`WTH-1`** | Epic | Android Weather App MVP Core & Infrastructure | MVP Scope |

## Stories & Tasks (Children of WTH-1)
| Jira Key | Issue Type | Title / Summary | BRD Reference | Refined Acceptance Criteria & Testing Rules |
| --- | --- | --- | --- | --- |
| **`WTH-2`** | Task | Project Setup, CI & Networking Foundation | Architecture & Setup | • Setup Hilt, Retrofit, Kotlinx Serialization, Room, DataStore, and Compose M3.<br>• Configure Open-Meteo base URLs (`https://api.open-meteo.com/v1/forecast`, `https://geocoding-api.open-meteo.com/v1/search`).<br>• Setup GitHub Actions CI for `./gradlew test lintDebug`.<br>• **Definition of Done:** Zero lint errors, passing project build. |
| **`WTH-3`** | Story | FR-01: Current Weather Display | FR-01 | • Map Open-Meteo fields: `temperature_2m`, `apparent_temperature`, `relative_humidity_2m`, `wind_speed_10m`, and `weather_code` (WMO codes).<br>• Expose `StateFlow<WeatherUiState>` in ViewModel.<br>• Unit tests (JUnit + MockK + Turbine) for success and network error states.<br>• Compose UI test verifying loading, content, and error views. |
| **`WTH-4`** | Story | FR-02: Hourly & 7-Day Forecast | FR-02 | • Parse hourly parameters (`temperature_2m`, `precipitation_probability`, `weather_code` for next 24h).<br>• Parse daily parameters (`temperature_2m_max`, `temperature_2m_min`, `precipitation_probability_max`, `weather_code` for 7 days).<br>• Horizontal lazy row for hourly strip, vertical list for daily forecast.<br>• Unit and Compose UI tests for forecast parsing and rendering. |
| **`WTH-5`** | Story | FR-03: City Search | FR-03 | • Integrate Open-Meteo Geocoding API (`/v1/search?name={query}&count=10&format=json`).<br>• Add search input debouncing (300ms) using Coroutines Flow (`debounce`, `distinctUntilChanged`).<br>• Display search results with city name, admin region, and country.<br>• Unit and UI tests for search success and empty/error states. |
| **`WTH-6`** | Story | FR-04: GPS Location Lookup | FR-04 | • Handle Android runtime permissions (`ACCESS_COARSE_LOCATION`/`ACCESS_FINE_LOCATION`).<br>• Fetch device GPS coordinates via FusedLocationProviderClient.<br>• Fetch forecast for current coordinates; fall back gracefully to default city if permission denied.<br>• Unit & UI tests covering granted, denied, and fallback states. |
| **`WTH-7`** | Story | FR-05: Saved Locations & Offline Cache | FR-05 | • Room Database caching of last successful forecast payload + timestamp.<br>• DataStore persistence for favorite cities.<br>• **Offline Caching Rule:** When Retrofit throws `IOException` or `UnknownHostException`, load cached forecast from Room and render with an "Offline Mode (Cached: timestamp)" banner.<br>• Unit tests for Room repository caching and offline fallback flow. |
| **`WTH-8`** | Task | FR-06: Settings & CC BY 4.0 Attribution | FR-06 | • DataStore persistence for temperature unit (°C/°F) and wind speed unit (km/h/mph).<br>• Dynamic unit conversion logic in Domain/UI layer.<br>• Open-Meteo CC BY 4.0 attribution notice clearly visible in Settings/About screen.<br>• Unit tests for DataStore unit preferences. |
| **`WTH-9`** | Task | FR-07: Error & Loading States | FR-07 | • Shimmer/loading placeholders during initial fetches and searches.<br>• User-friendly error message view with "Retry" button on network timeouts or HTTP errors.<br>• ViewModel unit tests verifying error emission and retry handling.<br>• Compose UI tests verifying loading and error-retry flows. |
