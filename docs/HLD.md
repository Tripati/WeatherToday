# High-Level Design (HLD): WeatherToday

| Metadata Field | Value |
| --- | --- |
| **Author** | Senior Android Architect |
| **Status** | Proposed & Ready for Review |
| **Target Architecture** | Clean Architecture + MVVM + UDF + Multi-Module |

---

## 1. Architectural Overview

**WeatherToday** is built on **Clean Architecture**, **MVVM (Model-View-ViewModel)**, and **Unidirectional Data Flow (UDF)** principles using **Jetpack Compose**. The architecture strictly separates concerns into independent layers to ensure high testability, maintainability, and scalability.

```mermaid
graph TD
    UI[Jetpack Compose UI] -->|User Actions / Events| VM[ViewModel]
    VM -->|StateFlow / UI State| UI
    VM -->|Invokes| UC[Domain Use Cases]
    UC -->|Queries| REPO[Repositories]
    REPO -->|Remote Data| NET[Retrofit / Open-Meteo API]
    REPO -->|Local Persistence| DB[Room Database]
    REPO -->|User Preferences| DS[Jetpack DataStore]
```

---

## 2. Multi-Module Gradle Structure

To enforce separation of concerns and speed up incremental compilation times, the project is structured as a multi-module Gradle project:

```mermaid
graph TD
    app --> feature_weather
    app --> feature_search
    app --> feature_settings
    feature_weather --> core_model
    feature_search --> core_model
    feature_settings --> core_model
    feature_weather --> core_network
    feature_search --> core_network
    feature_weather --> core_database
    feature_settings --> core_datastore
    core_network --> core_model
    core_database --> core_model
    core_datastore --> core_model
```

### Module Descriptions:
- **`:app`**: Application entry point, Hilt Application class, App NavGraph, and theme definitions.
- **`:feature:weather`**: Weather screen UI, ViewModel, and weather-specific use cases.
- **`:feature:search`**: City search screen, ViewModel, and geocoding logic.
- **`:feature:settings`**: Settings screen, unit toggle management, and attribution view.
- **`:core:network`**: Retrofit / OkHttp clients, Open-Meteo API service interfaces, and DTO serializers.
- **`:core:database`**: Room database, entities, DAOs, and offline caching repositories.
- **`:core:datastore`**: Jetpack DataStore preferences for units (°C/°F, km/h/mph) and last selected location.
- **`:core:model`**: Shared domain models, immutable data classes, and business error types.

---

## 3. Data Flow & Offline-First Strategy

WeatherToday implements an **Offline-First** architecture pattern:
1. **Repository** acts as the single source of truth.
2. When a forecast request is initiated, the repository attempts to fetch fresh data from the **Open-Meteo API**.
3. On success, the remote DTO is mapped to a domain model, persisted in the **Room database** with a timestamp, and emitted to the UI via `Flow`.
4. On network failure (`IOException`, `UnknownHostException`), the repository gracefully falls back to the **Room database cache**, attaches an offline metadata wrapper, and emits the cached forecast to the UI.

---

## 4. Concurrency & Dependency Injection

- **Coroutines & Flow:** Asynchronous operations are managed entirely via Kotlin Coroutines. State is exposed to the UI reactively using `StateFlow`. Dispatchers are injected via Hilt to ensure thread safety and testability.
- **Hilt DI:** Dependency injection is configured using Google Hilt across all modules, providing singleton instances of `Retrofit`, `OkHttpClient`, `RoomDatabase`, and `DataStore`.

## Implemented module boundaries

| Module | Responsibility |
| --- | --- |
| `:app` | Hilt composition, Compose destinations and ViewModels, Navigation Compose, foreground location |
| `:core:model` | Immutable models, repository interfaces and weather conversions |
| `:core:network` | Retrofit interfaces, Open-Meteo DTOs and HTTP contract tests |
| `:core:database` | Room schema, coordinate-keyed DAO and invalidation flows |
| `:core:data` | Live and demo data, repository implementations and DataStore |
| `:core:designsystem` | Shared typography and Material 3 theme |

Feature destinations currently share the app module. Room publishes cached city forecasts and favourites. A live refresh updates Room after a successful HTTP response. DataStore holds user preferences and explicit city selections. The device-location forecast remains in memory.
