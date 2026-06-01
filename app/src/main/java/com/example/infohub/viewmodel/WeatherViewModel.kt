package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.infohub.data.model.ForecastItem
import com.example.infohub.data.model.WeatherResponse
import com.example.infohub.data.repository.WeatherRepository
import com.example.infohub.util.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val currentWeather: WeatherResponse? = null,
    val forecastItems: List<ForecastItem> = emptyList(),
    val cityName: String = Constants.DEFAULT_CITY,
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        loadWeather()
    }

    fun loadWeather() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val city = _uiState.value.cityName
                val current = repository.getCurrentWeather(city)
                val forecast = repository.getForecast(city)
                _uiState.value = _uiState.value.copy(
                    currentWeather = current,
                    forecastItems = forecast.list ?: emptyList(),
                    cityName = current.name ?: city,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "天气加载失败"
                )
            }
        }
    }

    fun changeCity(city: String) {
        _uiState.value = _uiState.value.copy(cityName = city)
        loadWeather()
    }
}

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return WeatherViewModel(repository) as T
    }
}
