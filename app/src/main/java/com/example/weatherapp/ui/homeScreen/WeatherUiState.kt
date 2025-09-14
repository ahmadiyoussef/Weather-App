package com.example.weatherapp.ui.homeScreen

import androidx.compose.runtime.Immutable

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data object Error : WeatherUiState
    data class Data(
        val tiles: List<WeatherCityUi>,
        val isRefreshing: Boolean,
        val search: String
    ) : WeatherUiState
}

@Immutable
data class WeatherCityUi(
    val name: String,
    val currentTempC: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val isMyLocation: Boolean = false,
    val timeText: String = "21:07"
)