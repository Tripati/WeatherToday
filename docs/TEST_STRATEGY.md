# Testing Strategy: WeatherToday

| Metadata Field | Value |
| --- | --- |
| **Author** | Senior Android Architect |
| **Status** | Proposed & Ready for Review |

---

## 1. Testing Pyramid & Principles

WeatherToday enforces a rigorous testing standard to guarantee stability, prevent regressions, and meet the $\ge 80\%$ code coverage requirement specified in [AGENTS.md](file:///Users/a247395/Projects/WeatherToday/AGENTS.md).

```mermaid
graph TD
    UI[Compose UI Instrumented Tests (Espresso / ComposeTestRule)] --> INT[Integration Tests (Room / Retrofit MockWebServer)]
    INT --> UNIT[Unit Tests (JUnit 5 + MockK + Turbine for ViewModels & UseCases)]
```

---

## 2. Unit Testing Stack & Guidelines
- **Libraries:** JUnit 5, MockK (mocking dependencies), Turbine (testing Kotlin `Flow` and `StateFlow`), Kotlinx Coroutines Test (`StandardTestDispatcher`).
- **Scope:**
  - **ViewModels:** Verify state transitions (`Loading` -> `Success` / `Error`), error handling, and unit conversions.
  - **Use Cases:** Validate domain logic and data transformations.
  - **Repositories:** Test successful network fetch, offline cache fallback on `IOException`, and Room database operations.

---

## 3. UI Testing Stack & Guidelines
- **Libraries:** Jetpack Compose `createAndroidComposeRule` / `createComposeRule`.
- **Scope:**
  - Verify loading shimmer states.
  - Verify populated current weather, hourly strip, and 7-day forecast rendering.
  - Verify city search input and result selection.
  - Verify error state rendering and clicking the "Retry" button.

---

## 4. Quality Gate & CI Verification
- **Local verification:** Run `./gradlew testDebugUnitTest lintDebug assembleDebug` before opening a PR. Unit tests, lint, and debug assembly must pass with zero lint errors. Record lint warnings in the PR evidence and address warnings introduced by the change.
- **CI Enforcement:** Android CI runs unit tests, lint, and debug assembly for PRs targeting `develop` and pushes to `develop`, `feat/**`, `fix/**`, or legacy `feature/**` branches. Manual dispatch remains available.

## Implemented test suites

Use `testDebugUnitTest` for JUnit, MockK, Turbine, conversions and MockWebServer contract checks. Use `connectedDebugAndroidTest` for the package assertion and deterministic Compose demo journey. The latter verifies the demo dashboard, Fahrenheit and chart navigation. See the implementation status for executed results and journeys still awaiting automated coverage.

## Production review regressions

`DashboardViewModelTest` exercises the production dashboard and search flows with controlled dependencies, including HTTP retry, offline cache, in-flight cancellation, and manual city selection while a location request is pending. `RepositoryTest` checks forecast cache preservation, geocoding result and failure handling, and DataStore preferences with malformed values. The Open-Meteo contract suite covers omitted geocoding metadata. `ProductionDestinationsTest` drives loading, failure, and retry through the real Compose navigation and ViewModel with deterministic repository responses.
