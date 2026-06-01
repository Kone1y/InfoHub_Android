package com.example.infohub.ui.screens.weather

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.infohub.ui.components.*
import com.example.infohub.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    onCitySearchClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        uiState.cityName,
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                actions = {
                    IconButton(onClick = onCitySearchClick) {
                        Icon(Icons.Default.LocationOn, contentDescription = "切换城市")
                    }
                    IconButton(onClick = { viewModel.loadWeather() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> LoadingIndicator(modifier = Modifier.padding(padding))
            uiState.error != null -> {
                val errorMsg = uiState.error ?: ""
                Box(modifier = Modifier.padding(padding)) {
                    ErrorMessage(message = errorMsg, onRetry = { viewModel.loadWeather() })
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    uiState.currentWeather?.let { weather ->
                        WeatherCurrentCard(weather = weather)

                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.forecastItems.isNotEmpty()) {
                            WeatherForecastCard(forecastItems = uiState.forecastItems)
                        }
                    }
                }
            }
        }
    }
}
