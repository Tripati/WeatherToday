package com.weathertoday.app.data.repository

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity
data class CachedForecast(@PrimaryKey val coordinates: String, val payload: String, val updated: Long)

@Entity
data class SavedCity(@PrimaryKey val coordinates: String, val payload: String)

@Dao
interface WeatherDao {
    @Query("SELECT * FROM CachedForecast WHERE coordinates = :key")
    fun observe(key: String): Flow<CachedForecast?>

    @Query("SELECT * FROM CachedForecast WHERE coordinates = :key")
    suspend fun cached(key: String): CachedForecast?

    @Upsert
    suspend fun save(forecast: CachedForecast)

    @Query("SELECT * FROM SavedCity ORDER BY rowid DESC")
    fun favourites(): Flow<List<SavedCity>>

    @Upsert
    suspend fun save(city: SavedCity)

    @Query("DELETE FROM SavedCity WHERE coordinates = :key")
    suspend fun remove(key: String)
}

@Database(entities = [CachedForecast::class, SavedCity::class], version = 1, exportSchema = false)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weather(): WeatherDao
}
