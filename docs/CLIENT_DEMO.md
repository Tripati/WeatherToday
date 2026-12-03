# Client demo

1. Launch with Demo mode off and internet access. Check that Bengaluru is labeled as the default city on a fresh install.
2. Check current conditions, scroll the next 24 hours and seven-day outlook, and open **Forecast charts**.
3. Search for London and select the result in the United Kingdom. Save London and Bengaluru from their dashboards, then switch between the two through **Favourites**.
4. Set **Fahrenheit** and **Dark** in Settings. Check temperatures and charts after returning to Home.
5. Keep an already loaded city selected, disable network connectivity on the emulator, and pull to refresh. The dashboard should continue to display the last successful forecast and identify it as cached. Restore connectivity and check for a background refresh.
6. Enable **Demo mode** in Settings. Show sunny, rain, cloud, snow, thunderstorms, and clear night. For error handling, choose **Network error**. For a deterministic cache example, choose **Offline cached weather**. For an empty search, choose **Empty search results** and type a city name.

Demo mode is identified in every destination. The demo cache scenario is simulated, while step 5 exercises the real Room cache.

## Emulator screenshots

- [Live dashboard](screenshots/dashboard.png)
- [Hourly forecast](screenshots/hourly-forecast.png)
- [Seven-day forecast](screenshots/seven-day-forecast.png)
- [Forecast charts](screenshots/forecast-charts.png)
- [London search](screenshots/city-search.png)
- [Favourites](screenshots/favourites.png)
- [Settings](screenshots/settings.png)
- [Dark mode](screenshots/dark-mode.png)
- [Offline cold start](screenshots/offline.png)
- [Sunny demo](screenshots/demo-mode.png)
- [Demo network error](screenshots/demo-network-error.png)
