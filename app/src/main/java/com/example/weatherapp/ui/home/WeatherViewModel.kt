package com.example.weatherapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale


class WeatherViewModel : ViewModel() {

        private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
        val uiState: StateFlow<WeatherUiState> = _uiState

        private var currentSearch: String = ""

        init {
            // Simulate first load
            viewModelScope.launch {
                delay(600)
                _uiState.value = WeatherUiState.Data(
                    tiles = applyFilter(demoTiles, currentSearch),
                    isRefreshing = false,
                    search = currentSearch
                )
            }
        }

        fun refresh() {
            val data = _uiState.value as? WeatherUiState.Data
            _uiState.update {
                WeatherUiState.Data(
                    tiles = data?.tiles ?: applyFilter(demoTiles, currentSearch),
                    isRefreshing = true,
                    search = data?.search ?: currentSearch
                )
            }
            viewModelScope.launch {
                delay(800) // simulate network
                _uiState.value = WeatherUiState.Data(
                    tiles = applyFilter(demoTiles, currentSearch),
                    isRefreshing = false,
                    search = currentSearch
                )
            }
        }

        fun retry() {
            viewModelScope.launch {
                _uiState.value = WeatherUiState.Loading
                delay(600)
                _uiState.value = WeatherUiState.Data(
                    tiles = applyFilter(demoTiles, currentSearch),
                    isRefreshing = false,
                    search = currentSearch
                )
            }
        }

        fun setQuery(q: String) {
            currentSearch = q
            val data = _uiState.value as? WeatherUiState.Data
            _uiState.value = WeatherUiState.Data(
                tiles = applyFilter(demoTiles, currentSearch),
                isRefreshing = data?.isRefreshing ?: false,
                search = currentSearch
            )
        }

        private fun applyFilter(list: List<WeatherTileUi>, query: String): List<WeatherTileUi> {
            if (query.isBlank()) return list
            val q = query.lowercase(Locale.ROOT)
            return list.filter { it.city.lowercase(Locale.ROOT).contains(q) }
        }

        // --- demo data ---
        private val demoTiles = listOf(
            WeatherTileUi("Casablanca", 24, "Clear", 29, 19, isMyLocation = true),
            WeatherTileUi("Marrakesh", 32, "Mostly Clear", 39, 21),
            WeatherTileUi("Zagora", 32, "Clear", 37, 24),
            WeatherTileUi("Settat", 26, "Clear", 36, 19),
            WeatherTileUi("Ouarzazate", 29, "Clear", 36, 20)
        )
    }


