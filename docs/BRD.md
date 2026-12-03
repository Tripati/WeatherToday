# Business Requirements Document (BRD): WeatherToday

| Metadata Field | Value |
| --- | --- |
| **Document Status** | Approved for MVP Development |
| **Version** | 2.0 |
| **Last Updated** | 2026-12-03 |
| **Owner / Author** | Senior Business Analyst & Product Owner |
| **Jira Project Key** | [WTH] |
| **Target Release** | 2027-Jan-15 |

---

## 1. Executive Summary

**WeatherToday** is a native Android mobile application designed to provide users with fast, accurate, and intuitive weather information. Built using modern Android development practices (Kotlin, Jetpack Compose, Material 3), WeatherToday integrates with the free, open-source **Open-Meteo Weather API** and **Geocoding API**. The application aims to deliver a seamless, ad-free user experience for checking current conditions, hourly trends, and 7-day forecasts, supporting both online and offline caching capabilities, custom temperature units (°C/°F), and dynamic dark/light themes.

---

## 2. Business Objectives

- **User Empowerment:** Provide users with precise, real-time meteorological data for their current GPS location and saved favorite cities.
- **Cost Efficiency:** Eliminate third-party API key and subscription overhead by leveraging Open-Meteo (free for non-commercial use up to 10,000 daily API calls under CC BY 4.0 attribution).
- **Resilience & Reliability:** Ensure uninterrupted access to weather data through robust local Room database caching during network outages.
- **Enterprise-Grade SDLC:** Establish traceability from business requirements to Jira Epics/Stories (`WTH-*`), feature-branch GitHub pull requests, automated unit/UI tests, and CI pipelines.

---

## 3. Project Scope (MVP In-Scope)

- Current weather conditions (temperature, apparent temperature, humidity, wind speed, weather condition codes/icons).
- Hourly weather forecast (next 24 hours).
- Seven-day daily weather forecast (high/low temperatures, precipitation probability).
- Current device GPS location lookup with runtime permission handling.
- City search via Open-Meteo Geocoding API with region/country disambiguation.
- Favorite cities management (pinning/unpinning locations).
- Offline weather cache using Room database and DataStore.
- Temperature unit toggle (Celsius °C / Fahrenheit °F) and wind speed unit toggle (km/h / mph).
- Loading shimmer states, error handling views, and manual retry actions.
- Dynamic Material 3 Dark and Light themes conforming to system settings or user preference.

---

## 4. Out-of-Scope Features (Post-MVP)

- Push notifications for severe weather alerts or rain warnings.
- Home screen widgets and Wear OS companion app.
- Interactive radar and satellite precipitation maps.
- Monetization, advertisements, or paid commercial API tier migration (unless daily API thresholds are exceeded).

---

## 5. Stakeholders

| Stakeholder Role | Responsibility |
| --- | --- | --- |
| **Product Owner** | Defines product vision, backlog prioritization, and BRD approval. |
| **Senior Business Analyst** | Gathers requirements, defines acceptance criteria and traceability matrix. |
| **Android Engineering Team** | Implements UI/UX in Jetpack Compose, MVVM + Clean Architecture, and offline cache. |
| **QA / Testing Lead** | Executes unit tests (JUnit/MockK), Compose UI tests, and release validation. |
| **End Users** | Daily commuters, travelers, and outdoor enthusiasts seeking reliable weather data. |

---

## 6. User Personas

| Persona | Description | Primary Goal |
| --- | --- | --- |
| **Daily Commuter (Alex)** | Checks weather before leaving home for work. | Quick access to current weather and 24-hour temperature/rain outlook for the local area. |
| **Traveler (Elena)** | Monitors weather across multiple destination cities. | Fast city search, adding favorite cities, and switching between locations effortlessly. |
| **Outdoor Enthusiast (Sam)** | Plans weekend hiking and cycling trips. | Accurate 7-day forecast, wind speed, precipitation probability, and offline support in remote areas. |

---

## 7. Functional Requirements

| Req ID | Feature Area | Description | Jira Key |
| --- | --- | --- | --- |
| **FR-01** | City Search | Allow users to search cities by name or postal code using Open-Meteo Geocoding API with instant suggestions and country/region disambiguation. | `WTH-5` |
| **FR-02** | Current Weather | Fetch and display current temperature, feels-like temperature, humidity, wind speed, and weather condition icon for active coordinates. | `WTH-3` |
| **FR-03** | Hourly Forecast | Display a scrollable 24-hour hourly forecast strip showing time, temperature, weather icon, and precipitation probability. | `WTH-4` |
| **FR-04** | Seven-Day Forecast | Display a 7-day daily forecast list containing day of week, weather icon, high/low temperatures, and precipitation probability max. | `WTH-4` |
| **FR-05** | Current Device Location | Request runtime location permissions (`ACCESS_COARSE_LOCATION`/`ACCESS_FINE_LOCATION`), fetch GPS coordinates, and load weather automatically. | `WTH-6` |
| **FR-06** | Favourite Cities | Enable users to save/pin frequently visited cities to a local favourites list for quick switching and management. | `WTH-7` |
| **FR-07** | Offline Weather Cache | Persist last-successful forecast payload and saved cities in Room database; automatically render cached data with an offline banner when offline. | `WTH-7` |
| **FR-08** | Celsius & Fahrenheit Settings | Provide a settings toggle between Celsius (°C) / km/h and Fahrenheit (°F) / mph, persisted via DataStore and applied globally. | `WTH-8` |
| **FR-09** | Loading, Error & Retry States | Display shimmer loading placeholders during network calls and user-friendly error views with a "Retry" action on network timeouts or HTTP errors. | `WTH-9` |
| **FR-10** | Dark & Light Themes | Support dynamic Material 3 Dark and Light themes that automatically adapt to system settings or user override. | `WTH-2` |

---

## 8. Non-Functional Requirements

- **Performance:** Cold start to first-frame render under 2 seconds; API response timeout configured at 10 seconds.
- **Reliability:** 99.5% crash-free sessions; seamless offline fallback using local Room database cache.
- **Compatibility:** Minimum SDK API 26 (Android 8.0 Oreo); Target SDK latest stable Android release.
- **Accessibility:** Content descriptions on all icons, minimum 4.5:1 text contrast ratio, and support for system font scaling.
- **Security & Privacy:** Location data used strictly in-memory for weather retrieval; no third-party tracking or telemetry.

---

## 9. Business Rules

- **BR-01:** Open-Meteo attribution notice (CC BY 4.0) must be clearly visible in the Settings/About screen.
- **BR-02:** When location permission is denied, the app must gracefully fall back to a default location (e.g., user's last saved favorite or London) without crashing.
- **BR-03:** Network requests must be debounced by 300ms during city search input to prevent API rate limiting.
- **BR-04:** Cached weather data older than 24 hours must display an out-of-date warning badge when viewed offline.
- **BR-05:** Unit conversions (°C to °F, km/h to mph) must be computed dynamically in the Domain layer based on user preferences.

---

## 10. User Journeys

### Journey 1: First-Time Launch & GPS Location (`WTH-3`, `WTH-6`)
1. User opens WeatherToday for the first time.
2. App prompts for runtime location permission (`ACCESS_FINE_LOCATION`).
3. User grants permission; app fetches GPS coordinates and queries Open-Meteo.
4. App renders current weather, hourly forecast, and 7-day forecast with loading shimmer transitioning smoothly to content.

### Journey 2: City Search & Adding to Favourites (`WTH-5`, `WTH-7`)
1. User taps the search bar and types "Paris".
2. Geocoding API returns matching cities (Paris, France; Paris, Texas, etc.).
3. User selects "Paris, France". App loads Paris weather and displays a "Save to Favourites" action.
4. User taps favorite; Paris is saved in Room database and accessible instantly from the drawer/favourites list.

### Journey 3: Offline Mode Viewing (`WTH-7`)
1. User opens WeatherToday while device has no internet connection.
2. Retrofit throws `IOException`. Repository intercepts and loads last cached forecast from Room database.
3. App displays weather data alongside an offline indicator banner: *"Offline Mode - Showing cached data from 2 hours ago"*.

---

## 11. Acceptance Criteria

- **AC-01 (City Search):** Entering text in search triggers geocoding API with 300ms debounce; selecting a result updates weather data immediately.
- **AC-02 (Current Weather):** Temperature, feels-like, humidity, wind speed, and weather icon render correctly according to active units.
- **AC-03 (Hourly Forecast):** 24-hour horizontal strip displays correct hourly timestamps, icons, and temperatures.
- **AC-04 (7-Day Forecast):** Vertical list displays 7 days with day name, weather icon, high/low temperatures, and rain probability.
- **AC-05 (Device Location):** Prompt appears on first launch; granting permission loads local weather; denying permission falls back safely.
- **AC-06 (Favourite Cities):** Users can pin/unpin cities; pinned cities persist across app restarts via Room.
- **AC-07 (Offline Cache):** Offline launch successfully displays last cached forecast with an offline notification banner.
- **AC-08 (Units):** Toggling units in Settings instantly converts and updates all temperature and wind displays across the app.
- **AC-09 (States):** Shimmer placeholders appear during loading; error views with a working "Retry" button appear on network failure.
- **AC-10 (Themes):** App dynamically switches between Material 3 Dark and Light themes based on system settings or user preference.

---

## 12. Assumptions and Dependencies

- **Assumptions:** Users have internet connectivity for initial weather fetch; Open-Meteo API remains free and accessible under CC BY 4.0 terms.
- **Dependencies:** Retrofit / Ktor, Kotlinx Serialization, Room database, Jetpack DataStore, Hilt, Jetpack Compose Material 3, Google Play Services Location.

---

## 13. Risks and Mitigation

| Risk | Impact | Mitigation Strategy |
| --- | --- | --- |
| **Open-Meteo API Downtime** | High | Implement robust local Room caching so users can view previously fetched weather offline. |
| **Location Permission Denial** | Medium | Provide a smooth fallback to default or saved favorite locations with manual search enabled. |
| **API Rate Limiting (10,000 calls/day)** | Low | Cache weather responses locally for at least 30 minutes to reduce redundant network requests. |

---

## 14. Success Metrics (KPIs)

- **Crash-Free Rate:** $\ge 99.5\%$ across all user sessions.
- **Cold Start Latency:** $< 2.0$ seconds to first-frame render.
- **Test Coverage:** $\ge 80\%$ unit test coverage across ViewModels, UseCases, and Repositories (`./gradlew test`).
- **User Satisfaction:** High retention and positive ratings for fast load times and clean ad-free UI.

---

## 15. Requirements Traceability Matrix (RTM)

| Req ID | Requirement Name | Jira Key | Component / Layer | Unit Tests | UI Tests |
| --- | --- | --- | --- | --- | --- |
| **FR-01** | City Search | `WTH-5` | Data / Domain / UI | `SearchRepositoryTest` | `SearchScreenTest` |
| **FR-02** | Current Weather | `WTH-3` | Data / Domain / UI | `WeatherRepositoryTest` | `CurrentWeatherTest` |
| **FR-03** | Hourly Forecast | `WTH-4` | Data / Domain / UI | `ForecastUseCaseTest` | `HourlyForecastTest` |
| **FR-04** | Seven-Day Forecast | `WTH-4` | Data / Domain / UI | `ForecastUseCaseTest` | `DailyForecastTest` |
| **FR-05** | Current Device Location | `WTH-6` | UI / Location Services | `LocationHandlerTest` | `LocationPermissionTest` |
| **FR-06** | Favourite Cities | `WTH-7` | Room / Data / UI | `FavoriteDaoTest` | `FavoritesListTest` |
| **FR-07** | Offline Weather Cache | `WTH-7` | Room / Repository | `OfflineCacheTest` | `OfflineBannerTest` |
| **FR-08** | Celsius & Fahrenheit Settings | `WTH-8` | DataStore / UI | `SettingsRepositoryTest` | `SettingsScreenTest` |
| **FR-09** | Loading, Error & Retry States | `WTH-9` | UI / ViewModel | `WeatherViewModelTest` | `ErrorRetryStateTest` |
| **FR-10** | Dark & Light Themes | `WTH-2` | UI / Theme | N/A (Theme Test) | `ThemePreviewTest` |
