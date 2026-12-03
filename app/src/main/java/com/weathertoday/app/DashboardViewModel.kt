package com.weathertoday.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathertoday.app.data.repository.*
import com.weathertoday.app.domain.model.*
import com.weathertoday.app.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

data class DashboardState(
    val city: City = Bengaluru,
    val snapshot: ForecastSnapshot? = null,
    val loading: Boolean = true,
    val offline: Boolean = false,
    val error: Boolean = false,
    val defaultCity: Boolean = true
)

data class DashboardPreferences(
    val theme: String = "System",
    val demo: DemoScenario? = null,
    val city: City? = null,
    val recent: List<City> = emptyList(),
    val loaded: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: WeatherRepository,
    val settings: SettingsRepository,
    private val search: SearchRepository,
    private val json: Json,
    @ApplicationContext context: Context
) : ViewModel() {
    private val store = context.dataStore
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val deviceCity = MutableStateFlow<City?>(null)
    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()
    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()
    private val searchRetry = MutableStateFlow(0)
    private var refreshJob: Job? = null
    private var selectionJob: Job? = null
    private val _favouriteWeather = MutableStateFlow<Map<String, ForecastSnapshot>>(emptyMap())
    val favouriteWeather = _favouriteWeather.asStateFlow()
    val favourites = repository.favourites.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val preferences = store.data.map { prefs ->
        DashboardPreferences(
            prefs[THEME] ?: "System",
            DemoScenario.entries.find { it.name == prefs[DEMO] },
            prefs[CITY]?.let { json.decodeFromString<City>(it) },
            prefs[RECENT]?.let { json.decodeFromString<List<City>>(it) }.orEmpty(),
            loaded = true
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DashboardPreferences())

    val results = combine(_query, searchRetry, preferences.filter { it.loaded }.map { it.demo }.distinctUntilChanged()) { q, _, demo ->
        q.trim() to demo
    }.flatMapLatest { (q, demo) ->
        flow {
            if (q.length < 3) {
                emit(SearchUiState.Idle)
                return@flow
            }
            emit(SearchUiState.Loading)
            delay(300)
            if (demo != null) {
                emit(if (demo == DemoScenario.ERROR) SearchUiState.Error("Search is unavailable")
                    else SearchUiState.Results(if (demo == DemoScenario.EMPTY) emptyList()
                    else popularCities.filter { it.name.contains(q, ignoreCase = true) }))
            } else {
                search.searchCities(q).collect { result ->
                    emit(result.fold(
                        onSuccess = { SearchUiState.Results(it.distinctBy(City::coordinates)) },
                        onFailure = { SearchUiState.Error("Search is unavailable") }
                    ))
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState.Idle)

    private val online = callbackFlow {
        fun update() {
            trySend(connectivity.getNetworkCapabilities(connectivity.activeNetwork)
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true)
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
            }
            override fun onLost(network: Network) {
                trySend(false)
            }
        }
        connectivity.registerDefaultNetworkCallback(callback)
        update()
        awaitClose { connectivity.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged().stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        viewModelScope.launch {
            combine(preferences.filter { it.loaded }, deviceCity) { prefs, device ->
                val demo = prefs.demo
                val city = if (demo == null) device ?: prefs.city ?: Bengaluru
                else popularCities[demo.cityIndex]
                Triple(city, demo, demo == null && device == null && prefs.city == null)
            }.distinctUntilChanged().collect { (city, demo, defaultCity) ->
                selectionJob?.cancel()
                refreshJob?.cancel()
                _state.value = DashboardState(city = city, defaultCity = defaultCity)
                if (demo != null) {
                    _state.value = _state.value.copy(
                        snapshot = if (demo == DemoScenario.ERROR) null else demoForecast(city, demo),
                        loading = false, offline = demo == DemoScenario.OFFLINE,
                        error = demo == DemoScenario.ERROR
                    )
                } else {
                    selectionJob = launch {
                        if (!city.deviceLocation) {
                            launch {
                                repository.observe(city).collect { saved ->
                                    if (saved != null) _state.update { it.copy(snapshot = saved) }
                                }
                            }
                        }
                        online.collect { connected ->
                            if (connected) refresh(force = false)
                            else {
                                refreshJob?.cancel()
                                refreshJob = null
                                _state.update { it.copy(offline = true, loading = false) }
                            }
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            combine(favourites, preferences.filter { it.loaded }.map { it.demo }.distinctUntilChanged()) { cities, demo ->
                cities to demo
            }.collectLatest { (cities, demo) ->
                if (demo != null) {
                    _favouriteWeather.value = cities.associate { it.coordinates to demoForecast(it, demo) }
                } else if (cities.isEmpty()) {
                    _favouriteWeather.value = emptyMap()
                } else {
                    combine(cities.map { city ->
                        repository.observe(city).map { city.coordinates to it }
                    }) { snapshots ->
                        snapshots.mapNotNull { (key, value) -> value?.let { key to it } }.toMap()
                    }.collect { _favouriteWeather.value = it }
                }
            }
        }
    }

    fun refresh(force: Boolean = true) {
        if (!preferences.value.loaded || preferences.value.demo != null || refreshJob?.isActive == true) return
        val city = state.value.city
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = false) }
            try {
                val snapshot = repository.refresh(city, force)
                _state.update { it.copy(snapshot = snapshot, loading = false, offline = !online.value) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _state.update {
                    it.copy(loading = false, error = true,
                        offline = !online.value || error is java.io.IOException)
                }
            }
        }
    }

    fun refreshFavourites(force: Boolean = true) {
        if (!preferences.value.loaded || preferences.value.demo != null || !online.value) return
        viewModelScope.launch {
            favourites.value.forEach { city ->
                try {
                    repository.refresh(city, force)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    // Preserve the last successful snapshot.
                }
            }
        }
    }

    fun query(value: String) { _query.value = value }
    fun retrySearch() { searchRetry.update { it + 1 } }
    fun select(city: City) {
        if (preferences.value.demo != null) {
            val index = popularCities.indexOfFirst { it.coordinates == city.coordinates }
            demo(DemoScenario.entries.take(4).getOrNull(index) ?: DemoScenario.SUNNY)
            return
        }
        viewModelScope.launch {
            store.edit {
                it[CITY] = json.encodeToString(City.serializer(), city)
                val recent = (listOf(city) + preferences.value.recent).distinctBy(City::coordinates).take(6)
                it[RECENT] = json.encodeToString(recent)
            }
            deviceCity.value = null
        }
    }
    fun selectDevice(city: City) { deviceCity.value = city }
    fun favourite(city: City, saved: Boolean) = viewModelScope.launch {
        if (!city.deviceLocation) repository.saveFavourite(city, saved)
    }
    fun temperature(unit: TemperatureUnit) = viewModelScope.launch { settings.setTemperatureUnit(unit) }
    fun wind(unit: WindSpeedUnit) = viewModelScope.launch { settings.setWindSpeedUnit(unit) }
    fun theme(value: String) = viewModelScope.launch { store.edit { it[THEME] = value } }
    fun demo(value: DemoScenario?) = viewModelScope.launch {
        store.edit { if (value == null) it.remove(DEMO) else it[DEMO] = value.name }
    }
    fun clearRecent() = viewModelScope.launch { store.edit { it.remove(RECENT) } }

    private companion object {
        val CITY = stringPreferencesKey("selected_city")
        val RECENT = stringPreferencesKey("recent_cities")
        val DEMO = stringPreferencesKey("demo_scenario")
        val THEME = stringPreferencesKey("theme")
    }
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Results(val cities: List<City>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}
