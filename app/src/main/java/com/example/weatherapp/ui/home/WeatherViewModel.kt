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
            delay(800)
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

    private fun applyFilter(list: List<WeatherCityUi>, query: String): List<WeatherCityUi> {
        if (query.isBlank()) return list
        val q = query.lowercase(Locale.ROOT)
        return list.filter { it.name.lowercase(Locale.ROOT).contains(q) }
    }


    private val demoTiles = listOf(
        WeatherCityUi("Casablanca", currentTempC = 24, condition = "Sunny",  highC = 28, lowC = 19, isMyLocation = true),
        WeatherCityUi("Rabat",      currentTempC = 22, condition = "Cloudy", highC = 25, lowC = 18),
        WeatherCityUi("Marrakech",  currentTempC = 32, condition = "Sunny",  highC = 37, lowC = 21),
        WeatherCityUi("Tangier",    currentTempC = 20, condition = "Rainy",  highC = 22, lowC = 17),
        WeatherCityUi("Fes",        currentTempC = 26, condition = "Clear",  highC = 31, lowC = 18)
    )
    }


