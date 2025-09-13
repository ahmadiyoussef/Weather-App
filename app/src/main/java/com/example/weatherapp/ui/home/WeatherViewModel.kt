package com.example.weatherapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherViewModel: ViewModel() {


        private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
        val uiState: StateFlow<WeatherUiState> = _uiState

        init {
            viewModelScope.launch {
                delay(600)
                _uiState.value = WeatherUiState.Data(tiles = demoTiles, isRefreshing = false)
            }
        }

        fun refresh() {
            val data = _uiState.value as? WeatherUiState.Data
            _uiState.update { WeatherUiState.Data(tiles = data?.tiles ?: demoTiles, isRefreshing = true) }
            viewModelScope.launch {
                delay(800)
                _uiState.value = WeatherUiState.Data(tiles = demoTiles, isRefreshing = false)
            }
        }

        fun retry() {
            viewModelScope.launch {
                _uiState.value = WeatherUiState.Loading
                delay(600)
                _uiState.value = WeatherUiState.Data(tiles = demoTiles, isRefreshing = false)
            }
        }


        private val demoTiles = listOf(
            WeatherTileUi("Casablanca", 24, "Clear", 29, 19, isMyLocation = true),
            WeatherTileUi("Marrakesh", 32, "Mostly Clear", 39, 21),
            WeatherTileUi("Zagora", 32, "Clear", 37, 24),
            WeatherTileUi("Settat", 26, "Clear", 36, 19),
            WeatherTileUi("Ouarzazate", 29, "Clear", 36, 20)
        )


}