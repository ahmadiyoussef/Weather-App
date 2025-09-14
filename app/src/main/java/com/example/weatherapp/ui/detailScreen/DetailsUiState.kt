package com.example.weatherapp.ui.detailScreen


sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data object Error : DetailsUiState
    data class Data(
        val details: WeatherDetailsUi,
        val isInList: Boolean
    ) : DetailsUiState
}