package com.weathertoday.app.data.repository

import com.weathertoday.app.data.remote.WeatherApiService
import com.weathertoday.app.domain.model.City
import com.weathertoday.app.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SearchRepositoryImpl(
    private val apiService: WeatherApiService
) : SearchRepository {

    override suspend fun searchCities(query: String): Flow<Result<List<City>>> = flow {
        val result = try {
            val response = apiService.searchCities(name = query)
            val cities = response.results?.map { dto ->
                City(
                    id = dto.id,
                    name = dto.name,
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                    country = dto.country,
                    adminRegion = dto.adminRegion
                )
            } ?: emptyList()
            Result.success(cities)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
    }
}
