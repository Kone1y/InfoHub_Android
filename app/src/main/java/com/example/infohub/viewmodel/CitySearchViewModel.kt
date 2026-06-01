package com.example.infohub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.infohub.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CitySearchUiState(
    val query: String = "",
    val recentCities: List<String> = emptyList(),
    val searchResults: List<String> = emptyList()
)

class CitySearchViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CitySearchUiState())
    val uiState: StateFlow<CitySearchUiState> = _uiState.asStateFlow()

    private val _recentCities = mutableListOf("Beijing", "Shanghai", "Guangzhou", "Shenzhen", "Chengdu")

    init {
        _uiState.value = _uiState.value.copy(recentCities = _recentCities.toList())
    }

    fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(searchResults = emptyList())
        }
    }

    fun searchCity() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) return

        viewModelScope.launch {
            try {
                repository.getCurrentWeather(query)
                if (!_recentCities.contains(query)) {
                    _recentCities.add(0, query)
                    if (_recentCities.size > 10) _recentCities.removeAt(_recentCities.size - 1)
                }
                _uiState.value = _uiState.value.copy(
                    recentCities = _recentCities.toList()
                )
            } catch (_: Exception) {
                // City name invalid, don't update list
            }
        }
    }
}
