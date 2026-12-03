package com.weathertoday.app

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.weathertoday.app.data.remote.WeatherApiService
import com.weathertoday.app.data.repository.*
import com.weathertoday.app.domain.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class WeatherTodayApplication : Application()

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun json() = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun storage(@ApplicationContext context: Context): WeatherDatabase =
        Room.databaseBuilder(context, WeatherDatabase::class.java, "weather.db").build()

    @Provides
    @Singleton
    fun client(): OkHttpClient =
        OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS).build()

    private fun service(url: String, client: OkHttpClient, json: Json): WeatherApiService =
        Retrofit.Builder().baseUrl(url).client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build().create(WeatherApiService::class.java)

    @Provides
    @Singleton
    fun weather(client: OkHttpClient, json: Json, db: WeatherDatabase): WeatherRepository =
        WeatherRepositoryImpl(service("https://api.open-meteo.com/", client, json), db, json)

    @Provides
    fun search(client: OkHttpClient, json: Json): SearchRepository =
        SearchRepositoryImpl(service("https://geocoding-api.open-meteo.com/", client, json))

    @Provides
    fun connectivity(monitor: NetworkMonitor): ConnectivityMonitor = monitor

    @Provides
    fun settings(@ApplicationContext context: Context, json: Json): SettingsRepository =
        SettingsRepositoryImpl(context.dataStore, json)
}
