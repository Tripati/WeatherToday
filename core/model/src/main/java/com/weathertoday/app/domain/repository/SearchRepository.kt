package com.weathertoday.app.domain.repository

import com.weathertoday.app.domain.model.City
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    suspend fun searchCities(query: String): Flow<Result<List<City>>>
}
