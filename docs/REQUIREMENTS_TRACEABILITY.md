# Requirements traceability

Local mapping follows the approved BRD. The local backlog uses project WTH, while the current branch starts with WNA. Jira connectivity and issue state are unverified.

| BRD criteria | Local Jira | Implementation and evidence |
| --- | --- | --- |
| AC-01 city search | WTH-5 | Retrofit geocoding, three-character minimum and 300 ms debounce in DashboardViewModel. Existing SearchViewModel tests cover the earlier search flow. |
| AC-02 current weather | WTH-3 | Room-backed forecast, weather hero, nullable measurements, WMO and conversion unit tests. |
| AC-03–04 forecasts | WTH-4 | 24 upcoming slots and seven days, chart destination, contract test and demo journey. |
| AC-05 location | WTH-6 | Explicit foreground approximate location, settings recovery, timeout and manual selection. First-launch permission prompt and permission-state tests are pending. |
| AC-06–07 persistence | WTH-7 | Coordinate-keyed Room favourites and forecast cache, offline indication and reconnect refresh. Raw device location remains in memory. |
| AC-08 units | WTH-8 | Persisted independent temperature and wind choices, conversions and Compose demo journey. |
| AC-09 loading and retry | WTH-9 | Loading placeholders, retry, empty search, offline messaging and deterministic error. |
| AC-10 themes | WTH-2 | System, light and dark options persisted via DataStore. |
| Demo and delivery | WTH-1 / local additions | Nine demo scenarios, splash, CI and emulator evidence as recorded in implementation status. |
