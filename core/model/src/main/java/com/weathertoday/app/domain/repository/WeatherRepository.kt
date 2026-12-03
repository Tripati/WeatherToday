package com.weathertoday.app.domain.repository

import com.weathertoday.app.domain.model.*
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observe(city: City): Flow<ForecastSnapshot?>
    val favourites: Flow<List<City>>
    suspend fun saveFavourite(city: City, saved: Boolean)
    suspend fun refresh(city: City, force: Boolean = false): ForecastSnapshot

    suspend fun getForecast(latitude: Double, longitude: Double): Flow<Result<WeatherForecast>>
}
