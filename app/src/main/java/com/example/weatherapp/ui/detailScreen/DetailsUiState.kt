package com.example.weatherapp.ui.detailScreen


sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data object Error : DetailsUiState
    data class Data(
        val details: WeatherDetailsUi,
        val isInList: Boolean
    ) : DetailsUiState
}


data class WeatherDetailsUi(
    val cityName: String,
    val tempC: Int,
    val humidityPct: Int,
    val windMS: Double,
    val pressureHpa: Double
)
