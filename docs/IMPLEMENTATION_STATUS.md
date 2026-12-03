# WeatherToday implementation status

**Build:** Debug APK built and installed on the Medium Phone API 36.1 emulator. Application ID `com.weathertoday.app`. Minimum SDK declared as 26. Runtime testing used the API 36.1 emulator.

## Implemented

- Live Open-Meteo forecasts and geocoding, a Material 3 dashboard, 24-hour strip, seven-day forecast, insights and charts.
- Four bottom navigation destinations, a forecast detail destination, Android splash branding and a weather launcher icon.
- Coordinate-keyed Room cache and favourites; persisted search recents, city selection, units, theme and demo settings in DataStore.
- Foreground approximate location with permission handling, an eight-second retrieval timeout and manual city fallback.
- Deterministic demos and a visible demo indicator. Live mode is the default on a fresh install.
- GitHub Actions workflow with build, lint, unit testing and APK artifact upload. The hosted workflow has yet to run.

## Verification

| Check | Result |
| --- | --- |
| `./gradlew testDebugUnitTest` | 15 passed, zero failures |
| `./gradlew lintDebug` | Passed. App lint reported 0 errors and 31 warnings, including dependency updates and unused template resources. |
| `./gradlew assembleDebug` | Passed. APK at `app/build/outputs/apk/debug/app-debug.apk`. |
| `./gradlew connectedDebugAndroidTest` | 4 passed on the API 36.1 phone AVD, including one Compose demo journey and two Room integration checks. |
| Live API | Verified live Bengaluru and London forecasts and London geocoding on the emulator. |
| Navigation | Visited dashboard, forecast charts, search, favourites and settings. |
| Display settings | Verified Fahrenheit and dark mode on the dashboard. |
| Offline cold start | Disabled connectivity and relaunched. Room supplied the previous forecast and the dashboard displayed its cached forecast banner. |
| Demo | Verified Sunny Bengaluru and the simulated network error on the emulator. |

## Remaining scope

- Feature destinations remain in `:app`. See [HLD](HLD.md) for the six modules.
- Location is requested through the explicit **Use location** action. First-launch permission prompting is still pending. Raw device location remains in memory and its forecast is not stored in Room.
- Automated tests do not yet cover the complete UI matrix, including permission states, theme switching, real offline UI, or every demo scenario. Tablet, TalkBack, font scaling and API 26 runtime testing remain unverified.
- Weather hero and daily chart changes use static condition imagery and gradient themes. Additional animation, dashboard and screen previews, and richer chart axes remain outstanding.

## Git and Jira

Work remains on `feature/WNA-5-city-search`, based on `3aed8d4`. Local requirement mapping uses the BRD's WTH issue family. Atlassian MCP was unavailable and the WNA/WTH discrepancy remains unresolved. No issue was transitioned, and no new branch, commit, push, pull request or merge was made. Existing staging was preserved.
