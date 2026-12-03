package com.weathertoday.app.data.repository

import com.weathertoday.app.data.remote.WeatherApiService
import com.weathertoday.app.domain.model.*
import com.weathertoday.app.domain.repository.WeatherRepository
import java.time.LocalDateTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class WeatherRepositoryImpl(
    private val apiService: WeatherApiService,
    database: WeatherDatabase,
    private val json: Json
) : WeatherRepository {
    private val dao = database.weather()
    private val refreshLocks = List(16) { Mutex() }

    override suspend fun getForecast(latitude: Double, longitude: Double) = flow {
        val city = City(0, "", latitude, longitude, null, null)
        val result = try {
            Result.success(refresh(city, force = true).weather)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
        emit(result)
    }

    override fun observe(city: City) = dao.observe(city.coordinates).map { it?.snapshot() }

    override val favourites = dao.favourites().map { rows ->
        rows.map { json.decodeFromString<City>(it.payload) }
    }

    override suspend fun saveFavourite(city: City, saved: Boolean) {
        if (saved) dao.save(SavedCity(city.coordinates, json.encodeToString(City.serializer(), city)))
        else dao.remove(city.coordinates)
    }

    override suspend fun refresh(city: City, force: Boolean): ForecastSnapshot {
        val key = city.coordinates
        val requestedAt = System.currentTimeMillis()
        return refreshLocks[(key.hashCode() and Int.MAX_VALUE) % refreshLocks.size].withLock {
            val saved = if (city.deviceLocation) null else dao.cached(key)
            if (saved != null && (saved.updated > requestedAt ||
                    (!force && requestedAt - saved.updated in 0 until REFRESH_WINDOW_MS))) {
                return@withLock saved.snapshot()
            }
            val dto = apiService.getForecast(latitude = city.latitude, longitude = city.longitude)
            val current = dto.currentDto ?: error("Current conditions are unavailable")
            val currentHour = LocalDateTime.parse(current.time).withMinute(0).withSecond(0)
            val hourly = dto.hourlyDto?.let { hours ->
                hours.time.withIndex().filter { (_, time) ->
                    LocalDateTime.parse(time) >= currentHour
                }.take(24).map { (index, time) ->
                    HourlyForecast(time, hours.temperature2m?.getOrNull(index),
                        hours.precipitationProbability?.getOrNull(index),
                        hours.weatherCode?.getOrNull(index), hours.uvIndex?.getOrNull(index))
                }
            }.orEmpty()
            val daily = dto.dailyDto?.let { days ->
                days.time.take(7).mapIndexed { index, date ->
                    DailyForecast(date, days.weatherCode?.getOrNull(index),
                        days.temperature2mMax?.getOrNull(index), days.temperature2mMin?.getOrNull(index),
                        days.precipitationProbabilityMax?.getOrNull(index),
                        days.sunrise?.getOrNull(index), days.sunset?.getOrNull(index))
                }
            }.orEmpty()
            val forecast = WeatherForecast(city.latitude, city.longitude, dto.timezone,
                CurrentWeather(current.time, current.temperature2m, current.relativeHumidity2m,
                    current.apparentTemperature, current.weatherCode, current.windSpeed10m,
                    current.windDirection, current.pressure, current.cloudCover, current.isDay != 0),
                hourly, daily)
            val updated = System.currentTimeMillis()
            if (!city.deviceLocation) {
                dao.save(CachedForecast(key, json.encodeToString(WeatherForecast.serializer(), forecast), updated))
            }
            ForecastSnapshot(forecast, updated)
        }
    }

    private fun CachedForecast.snapshot() = ForecastSnapshot(json.decodeFromString(payload), updated)
}
