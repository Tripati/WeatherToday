# Project Engineering Guidelines (AGENTS.md)

## Tech Stack & Architecture
- **Language & UI:** Kotlin with Jetpack Compose (Material 3) and single-activity architecture.
- **Architecture Pattern:** MVVM + Clean Architecture (`data/`, `domain/`, `ui/` packages).
- **Concurrency:** Kotlin Coroutines and `StateFlow` / `Flow` (never block the main thread).
- **Networking:** Retrofit (or Ktor) with Kotlinx Serialization targeting Open-Meteo (`https://api.open-meteo.com/v1/forecast` and `https://geocoding-api.open-meteo.com/v1/search`).
- **Local Persistence:** Room database for cached forecasts and DataStore for user unit preferences (°C/°F, km/h/mph).
- **Dependency Injection:** Hilt.

## Git & Jira Workflow
- Base all feature branches off `develop`, never `main`.
- Branch naming: `feat/WTH-<ticket-number>-<short-description>` or `fix/WTH-<ticket-number>-<short-description>`.
- Commit messages and PR titles must start with the Jira key (e.g., `WTH-1: Add Open-Meteo forecast service`).

## Testing & Verification Rules
- Every new Repository, UseCase, and ViewModel must include JUnit + MockK unit tests covering success, HTTP/network errors, and offline fallback.
- Every new Compose screen must include UI tests verifying loading, content, and error-retry states.
- Before finishing any task or opening a PR, run `./gradlew test lintDebug` and ensure zero errors.