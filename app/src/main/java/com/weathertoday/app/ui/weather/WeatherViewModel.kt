package com.weathertoday.app.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathertoday.app.domain.model.WeatherForecast
import com.weathertoday.app.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val weather: WeatherForecast, val isOffline: Boolean = false) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun loadForecast(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            weatherRepository.getForecast(latitude, longitude).collect { result ->
                result.fold(
                    onSuccess = { forecast ->
                        _uiState.value = WeatherUiState.Success(forecast)
                    },
                    onFailure = { error ->
                        _uiState.value = WeatherUiState.Error(error.message ?: "Unknown error")
                    }
                )
            }
        }
    }
}
