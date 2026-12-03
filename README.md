# WeatherToday

WeatherToday is an Android app for checking local conditions, comparing forecasts, and saving cities. It starts in live mode on a fresh install. Weather data and geocoding are provided by [Open-Meteo](https://open-meteo.com/) under CC BY 4.0.

## Run locally

Use JDK 25 and install Android SDK platform 37. Open the repository in Android Studio or configure the Android SDK path using `ANDROID_HOME` or an untracked `local.properties`. The app declares API 26 as its minimum SDK.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.weathertoday.app/.MainActivity
./gradlew connectedDebugAndroidTest
```

Choose **Use location** to request approximate foreground location or **Search** to select a city. In Settings, enable **Demo mode** to run a deterministic scenario without weather service access.

- [Architecture](docs/HLD.md)
- [API contract](docs/API_CONTRACT.md)
- [Test strategy](docs/TEST_STRATEGY.md)
- [Client demo](docs/CLIENT_DEMO.md)
- [Requirements traceability](docs/REQUIREMENTS_TRACEABILITY.md)
- [Implementation status](docs/IMPLEMENTATION_STATUS.md)
- [Jira developer workflow](docs/JIRA_DEVELOPER_WORKFLOW.md)
