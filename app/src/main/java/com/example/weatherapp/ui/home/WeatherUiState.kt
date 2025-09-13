package com.example.weatherapp.ui.home

import androidx.compose.runtime.Immutable

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data object Error : WeatherUiState
    data class Data(
        val tiles: List<WeatherTileUi>,
        val isRefreshing: Boolean,
        val search: String
    ) : WeatherUiState
}

@Immutable
data class WeatherTileUi(
    val city: String,
    val currentTempC: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val isMyLocation: Boolean = false,
    val timeText: String = "21:07"
)