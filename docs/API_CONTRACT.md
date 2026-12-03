# API Contracts & DTO Models: WeatherToday

| Metadata Field | Value |
| --- | --- |
| **Author** | Senior Android Architect |
| **Status** | Proposed & Ready for Review |

---

## 1. Open-Meteo Weather Forecast API Contract

- **Base URL:** `https://api.open-meteo.com/v1/forecast`
- **Method:** `GET`
- **Authentication:** None required (free tier, non-commercial use)
- **Query Parameters:**
  - `latitude`: `Double` (WGS84)
  - `longitude`: `Double` (WGS84)
  - `current`: `temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m`
  - `hourly`: `temperature_2m,precipitation_probability,weather_code`
  - `daily`: `weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max`
  - `timezone`: `auto`

### Kotlinx Serialization DTOs:
```kotlin
@Serializable
data class ForecastResponseDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    @SerialName("current") val currentDto: CurrentDto?,
    @SerialName("hourly") val hourlyDto: HourlyDto?,
    @SerialName("daily") val dailyDto: DailyDto?
)

@Serializable
data class CurrentDto(
    val time: String,
    @SerialName("temperature_2m") val temperature2m: Double,
    @SerialName("relative_humidity_2m") val relativeHumidity2m: Int,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("wind_speed_10m") val windSpeed10m: Double
)

@Serializable
data class HourlyDto(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature2m: List<Double>,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int>,
    @SerialName("weather_code") val weatherCode: List<Int>
)

@Serializable
data class DailyDto(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("temperature_2m_max") val temperature2mMax: List<Double>,
    @SerialName("temperature_2m_min") val temperature2mMin: List<Double>,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int>
)
```

---

## 2. Open-Meteo Geocoding API Contract

- **Base URL:** `https://geocoding-api.open-meteo.com/v1/search`
- **Method:** `GET`
- **Query Parameters:**
  - `name`: `String` (search query)
  - `count`: `Int` (default 10)
  - `language`: `String` (default "en")
  - `format`: `String` ("json")

### Kotlinx Serialization DTOs:
```kotlin
@Serializable
data class GeocodingResponseDto(
    val results: List<CityDto>? = null
)

@Serializable
data class CityDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    @SerialName("admin1") val adminRegion: String?
)
```

## Dashboard field additions

- Current conditions also request `wind_direction_10m`, `surface_pressure`, `cloud_cover` and `is_day`.
- Hourly forecast adds `uv_index`. The current hour's entry supplies UV index and precipitation probability.
- Daily forecast adds `sunrise` and `sunset`.
- The app requests automatic timezone resolution. Missing optional measurements and null array elements remain unavailable in the UI.
