# ADR 001: Multi-Module Clean Architecture with MVVM + UDF & Room Offline-First Caching

| Metadata Field | Value |
| --- | --- |
| **Status** | Approved |
| **Date** | 2026-12-03 |
| **Author** | Senior Android Architect |

---

## 1. Context and Problem Statement
WeatherToday requires a scalable, robust, and highly testable architecture that supports clean separation of concerns, offline-first caching via Open-Meteo API, reactive state management, and fast multi-module compilation times for Android (Jetpack Compose).

---

## 2. Decision Drivers
- **Separation of Concerns:** Isolate UI presentation from business logic and data persistence.
- **Testability:** Enable unit testing of ViewModels and UseCases without Android framework dependencies.
- **Offline Resilience:** Ensure users can view weather data during network outages.
- **Build Performance:** Multi-module build parallelization to keep build times fast.

---

## 3. Considered Options

### Option A: Monolithic Single-Module App with MVC/MVP
- **Pros:** Simple initial setup.
- **Cons:** High coupling, difficult to test, slow builds as the codebase scales, tightly bound to Android framework.

### Option B: Multi-Module Clean Architecture + MVVM + UDF (Chosen)
- **Pros:**
  - Excellent separation of concerns across `:feature`, `:core`, and `:app` modules.
  - Strict unidirectional data flow (UDF) via `StateFlow`.
  - Independent unit testing for domain logic and data layers.
  - Faster incremental build times due to modular boundaries.
- **Cons:** Initial boilerplate overhead for setting up gradle modules and dependency injection graphs.

---

## 4. Decision Outcome
**Chosen Option:** **Option B (Multi-Module Clean Architecture + MVVM + UDF + Room Offline-First Caching)**.

### Consequences:
- **Positive:** High testability ($\ge 80\%$ test coverage), clean dependency inversion, robust offline experience using Room caching, and robust CI verification via `./gradlew test lintDebug`.
- **Negative:** Requires strict discipline in maintaining module boundaries and interface abstractions.
