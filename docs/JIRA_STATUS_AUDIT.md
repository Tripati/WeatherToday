# WeatherToday Jira status audit

**Audit date:** 3 December 2026
**Jira project:** WeatherTodayCore (`WTH`)
**Audited workspace:** `feature/WNA-5-city-search`, HEAD `3aed8d4` with local implementation changes. The branch name retains the historical WNA prefix.

## Result

| Metric | Count |
| --- | ---: |
| Total issues audited | 16 |
| Fully implemented, with verification pending | 5 |
| Partially implemented | 5 |
| Not started | 2 |
| Blocked by unknown issue scope | 4 |
| Fully verified against all acceptance criteria | 0 |
| Completed against the Definition of Done | 0 |
| Jira issues moved to Done | 0 |
| Jira issues reopened | 0 |
| Jira issues with unchanged statuses | 6 |
| Jira issues moved to In Progress | 10 |

**Overall implementation completion:** 5 of 16 issues are fully implemented, or **31.25%** by unweighted issue count. Excluding the four placeholder issues with unknown scope, this is 5 of 12, or **41.67%**. Definition of Done completion is **0%**. This is an issue-count measure, and the epic is included as one issue.

## Scope and evidence

- Jira returned one final page with 16 issues across all statuses. The pre-audit result contained 14 To Do issues and two In Progress issues, with zero Done issues. WTH-5 is an epic with WTH-6 through WTH-16 as children. The audit found no explicit dependency links in the fetched fields. The tool did not expose a parent key for the placeholder subtask WTH-4.
- Review sources include [AGENTS.md](../AGENTS.md), [BRD](BRD.md), [HLD](HLD.md), [LLD](LLD.md), Gradle configuration, the manifest, Compose entry points, API contracts, repository and persistence code, and test source in `:app`, `:core:model`, `:core:network`, `:core:database`, `:core:data` and `:core:designsystem`. No TODO or FIXME markers appeared in the scanned Kotlin sources. Legacy ViewModels have unit tests but are separate from the integrated dashboard paths.
- Ran `./gradlew testDebugUnitTest lintDebug assembleDebug connectedDebugAndroidTest`. Gradle succeeded. Unit tasks were up to date and XML reports contain 15 passing tests. Instrumentation ran on Medium Phone API 36.1 and XML records 4 passing tests. App lint reported 0 errors and 31 warnings. The debug APK was assembled.
- Existing manual captures were used as historical evidence for the live dashboard, forecasts, London search, favourites, Fahrenheit/dark mode, offline cold start and demo error. See the [capture index](CLIENT_DEMO.md#emulator-screenshots). These captures supplement the current automated run.
- All local references reviewed point to the baseline commit. A GitHub search returned no open, closed, or merged PRs, no matching remote feature branch, and no Actions runs for the baseline commit. The workflow exists locally. There is no hosted CI artifact or PR approval evidence.
- Jira exposes To Do, In Progress, In Review and Done. Transition IDs verified per issue were 11, 21, 31 and 41 respectively. No QA, Testing or Blocked status is available. Issues needing implementation or testing remained at or moved to In Progress, while review and Done were deferred until their gates are met. The four placeholder issues stayed at their prior statuses pending scope clarification.
- Ten confirmed transitions used ID 21, and each received one audit comment. Jira was queried again to verify final statuses. No transition or comment write failed.

## Issue audit

| Issue ID | Issue Title | Previous Status | Actual Implementation | Test Status | Updated Jira Status | Pending Work |
| --- | --- | --- | --- | --- | --- | --- |
| [WTH-1](https://weathertoday.atlassian.net/browse/WTH-1) | Task 1 | To Do | BLOCKED | No attributable test. The Jira description and comments were empty. | To Do | Clarify the placeholder's intended scope and acceptance criteria. Preserve the existing Jira status because WTH has no Blocked status and implementation cannot be inferred. |
| [WTH-2](https://weathertoday.atlassian.net/browse/WTH-2) | Task 2 | In Progress | BLOCKED | No attributable test. The Jira description and comments were empty. | In Progress | Clarify the placeholder's intended scope and acceptance criteria. Preserve the existing Jira status because WTH has no Blocked status and implementation cannot be inferred. |
| [WTH-3](https://weathertoday.atlassian.net/browse/WTH-3) | Task 3 | In Progress | BLOCKED | No attributable test. The Jira description and comments were empty. | In Progress | Clarify the placeholder's intended scope and acceptance criteria. Preserve the existing Jira status because WTH has no Blocked status and implementation cannot be inferred. |
| [WTH-4](https://weathertoday.atlassian.net/browse/WTH-4) | Subtask 2.1 | To Do | BLOCKED | No attributable test. The Jira description and comments were empty. | To Do | Clarify the placeholder's intended scope and acceptance criteria. Preserve the existing Jira status because WTH has no Blocked status and implementation cannot be inferred. |
| [WTH-5](https://weathertoday.atlassian.net/browse/WTH-5) | WeatherToday Android MVP | To Do | PARTIALLY IMPLEMENTED | 15 unit tests in current up-to-date reports, 4 emulator instrumentation tests passed, lint passed (0 errors, 31 warnings) and debug APK built. Existing captures cover live weather and offline cold start. | In Progress | WTH-6 through WTH-16 include remaining acceptance, regression and release work. First-launch location, hosted CI and human PR review are outstanding. |
| [WTH-6](https://weathertoday.atlassian.net/browse/WTH-6) | Search for a city or postal code | To Do | PARTIALLY IMPLEMENTED | Five passing SearchViewModel tests exercise an older path. The current instrumentation suite does not cover production search. | In Progress | Fix WTH-16 for omitted region or country and add WTH-15 production cancellation/error/retry coverage and a deterministic Compose selection test. Postal-code behavior remains unverified. |
| [WTH-7](https://weathertoday.atlassian.net/browse/WTH-7) | Display current weather for the selected location | To Do | IMPLEMENTED | Forecast parsing, conversion and WMO unit tests passed. The demo dashboard test passed and prior live Bengaluru/London captures show current conditions. | In Progress | Verify the full live dashboard metric and failure matrix through the production state, and complete PR review. |
| [WTH-8](https://weathertoday.atlassian.net/browse/WTH-8) | Display the next 24 hours and seven-day forecast | To Do | IMPLEMENTED | Forecast contract test and demo chart navigation passed. Prior emulator captures show both forecast sections. There is no dedicated 24/7 boundary test. | In Progress | Verify exact item counts, cross-midnight and DST boundaries, and nullable fields in the production forecast UI. |
| [WTH-9](https://weathertoday.atlassian.net/browse/WTH-9) | Load weather for the current device location | To Do | PARTIALLY IMPLEMENTED | The app built and launched on API 36.1. No dedicated permission or location instrumentation test exists. | In Progress | AC-05 requires first-launch prompting. Implement that behavior and verify grant/denial/fallback states on a device. |
| [WTH-10](https://weathertoday.atlassian.net/browse/WTH-10) | Save and switch between favourite cities | To Do | IMPLEMENTED | Room deduplication/removal test passed with an in-memory database. Prior emulator evidence shows Bengaluru and London in Favourites. | In Progress | Verify persistence across a real process restart and automate the Compose favourite journey. |
| [WTH-11](https://weathertoday.atlassian.net/browse/WTH-11) | Show the last forecast when offline | To Do | IMPLEMENTED | Room cache and failed refresh test passed. Prior emulator offline cold-start capture shows the cached forecast banner. | In Progress | Verify the 24-hour stale boundary and reconnect behavior end to end, and close the release review gate. |
| [WTH-12](https://weathertoday.atlassian.net/browse/WTH-12) | Personalize weather units and appearance | To Do | IMPLEMENTED | Conversion and settings unit reports passed. The Compose demo verified Fahrenheit. Prior emulator evidence shows dark mode. | In Progress | Verify real process-restart persistence, wind units on the dashboard, and system/light/dark behavior across all relevant screens. |
| [WTH-13](https://weathertoday.atlassian.net/browse/WTH-13) | Show loading, empty and retry states | To Do | PARTIALLY IMPLEMENTED | The older ViewModel state tests passed. Prior emulator evidence shows a simulated network error, while retry recovery is unverified. | In Progress | AC-09 calls for shimmer, while the app uses static placeholders and progress indicators. Verify production retry to success and search empty/error states in Compose. |
| [WTH-14](https://weathertoday.atlassian.net/browse/WTH-14) | Verify Android build and CI quality gates | To Do | PARTIALLY IMPLEMENTED | 15 unit tests in current up-to-date reports, 4 API 36.1 instrumentation tests passed, lint had 0 errors and the APK built. GitHub returned no PRs and no baseline runs. | In Progress | Hosted CI execution and its artifact are pending. Verify API 26 runtime, cold-start timing, TalkBack, contrast, and font scaling. Link a reviewed PR. |
| [WTH-15](https://weathertoday.atlassian.net/browse/WTH-15) | Test in-flight cancellation in production city search | To Do | NOT STARTED | The five passing search unit tests cover the older ViewModel. The test named for cancellation changes the query before the original request starts. | To Do | Add deterministic production-flow coverage for in-flight cancellation, obsolete results, success, empty, error and retry. |
| [WTH-16](https://weathertoday.atlassian.net/browse/WTH-16) | Fix city search when geocoding omits region or country | To Do | NOT STARTED | The forecast contract test passes and does not exercise geocoding. The geocoding defect was confirmed by source review only. | To Do | Give nullable country and admin1 fields defaults and add missing-field geocoding fixtures. |

## Source mapping and remaining development

- **WTH-1** · No attributable source file. No scope or acceptance criteria can be attributed.
- **WTH-2** · No attributable source file. No scope or acceptance criteria can be attributed.
- **WTH-3** · No attributable source file. No scope or acceptance criteria can be attributed.
- **WTH-4** · No attributable source file. No scope or acceptance criteria can be attributed.
- **WTH-5** · WeatherTodayApp.kt, MainActivity.kt, DashboardViewModel.kt, settings.gradle.kts Core forecast, search, favourites, preferences and offline behavior exist in the running app.
- **WTH-6** · DashboardViewModel.kt, WeatherTodayApp.kt, SearchRepositoryImpl.kt, GeocodingResponseDto.kt The app exposes live geocoding, a three-character minimum, a 300 ms debounce, coordinate-aware results, and forecast navigation. London selection was previously verified manually.
- **WTH-7** · WeatherTodayApp.kt, WeatherRepositoryImpl.kt, WeatherFormatting.kt The integrated dashboard renders live temperature, feels-like, humidity, wind and WMO conditions with local time, unit conversion and unavailable values.
- **WTH-8** · WeatherRepositoryImpl.kt, WeatherTodayApp.kt, ForecastResponseDto.kt The dashboard renders up to 24 upcoming hourly slots and seven daily entries with conditions, temperatures and precipitation probabilities.
- **WTH-9** · MainActivity.kt, AndroidManifest.xml, DashboardViewModel.kt Use location requests approximate foreground location and handles timeout, disabled services, denial and manual fallback. Device coordinates are held in memory.
- **WTH-10** · WeatherTodayApp.kt, DashboardViewModel.kt, WeatherRepositoryImpl.kt, WeatherDatabase.kt Favourites support add, remove and open actions and are keyed by coordinates in Room.
- **WTH-11** · DashboardViewModel.kt, WeatherTodayApp.kt, WeatherRepositoryImpl.kt, WeatherDatabase.kt Room stores successful forecasts per city. The dashboard shows the cached forecast, retrieval timestamp and stale warning. Connectivity changes trigger refresh.
- **WTH-12** · SettingsRepositoryImpl.kt, DashboardViewModel.kt, WeatherTodayApp.kt, MainActivity.kt, Theme.kt DataStore-backed temperature, wind and theme preferences update the integrated UI. Settings contains Open-Meteo attribution.
- **WTH-13** · WeatherTodayApp.kt, DashboardViewModel.kt Dashboard placeholders, search empty/error messages and retry actions are integrated.
- **WTH-14** ·  .github/workflows/android.yml, app/build.gradle.kts, settings.gradle.kts Local Gradle checks passed and an Android workflow defines test, lint, assembly and APK upload.
- **WTH-15** · DashboardViewModel.kt, SearchViewModelTest.kt Production search already debounces, but that is the subject under test.
- **WTH-16** · GeocodingResponseDto.kt, OpenMeteoContractTest.kt The defect remains visible in the current DTO.

Prioritize the geocoding defect and production search regression tests, then close first-launch location and loading-state acceptance gaps. Expand production UI evidence for current conditions, forecast boundaries, favourite persistence, stale/reconnect behavior, and unit/theme preferences. Complete API 26, startup, and accessibility checks before relying on hosted CI artifact and human PR review as release evidence.
