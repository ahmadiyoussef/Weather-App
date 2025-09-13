package com.example.weatherapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.weatherapp.data.local.CityStore
import com.example.weatherapp.data.model.ForecastRS
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll



class WeatherViewModel(
    private val repo: WeatherRepository,
    private val store: CityStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState

    private var currentSearch: String = ""

    init {
        viewModelScope.launch {
            store.citiesFlow.collect { names ->
                loadTiles(names)
            }
        }
    }


    fun refresh() {
        val snapshot = _uiState.value
        _uiState.update { state ->
            when (state) {
                is WeatherUiState.Data -> state.copy(isRefreshing = true)
                else -> WeatherUiState.Loading
            }
        }
        viewModelScope.launch {
            val names = store.citiesFlow.first()
            loadTiles(names)
        }
    }


    fun retry() {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            val names = store.citiesFlow.first()
            loadTiles(names)
        }
    }

    fun setQuery(q: String) {
        currentSearch = q
        val data = _uiState.value as? WeatherUiState.Data ?: return
        _uiState.value = data.copy(
            tiles = applyFilter(data.tiles, q),
            search = q
        )
    }



    private suspend fun loadTiles(names: List<String>) {
        try {

            val tiles = names.map { name ->
                viewModelScope.async {
                    val resolved = repo.resolveCity(name)
                    val forecast = repo.getForecastFor(name)
                    forecast.toWeatherCityUi(resolved.displayName)
                }
            }.awaitAll()

            _uiState.value = WeatherUiState.Data(
                tiles = applyFilter(tiles, currentSearch),
                isRefreshing = false,
                search = currentSearch
            )
        } catch (_: Exception) {
            _uiState.value = WeatherUiState.Error
        }
    }

    private fun applyFilter(list: List<WeatherCityUi>, query: String): List<WeatherCityUi> {
        if (query.isBlank()) return list
        val q = query.lowercase(Locale.ROOT)
        return list.filter { it.name.lowercase(Locale.ROOT).contains(q) }
    }

    private fun ForecastRS.toWeatherCityUi(displayName: String): WeatherCityUi {
        fun codeToState(code: Int?): String = when (code) {
            0 -> "Sunny"
            1, 2, 3 -> "Partly cloudy"
            45, 48 -> "Foggy"
            51, 53, 55, 61, 63, 65 -> "Rainy"
            71, 73, 75 -> "Snowy"
            95, 96, 99 -> "Thunderstorm"
            else -> "Cloudy"
        }

        val today = 0
        val hi = daily?.tMax?.getOrNull(today)?.toInt() ?: 0
        val lo = daily?.tMin?.getOrNull(today)?.toInt() ?: 0
        val temp = current?.temperatureC?.toInt() ?: 0
        val cond = codeToState(current?.weatherCode)

        return WeatherCityUi(
            name = displayName,
            currentTempC = temp,
            condition = cond,
            highC = hi,
            lowC = lo,
            isMyLocation = false,
            timeText = "now"
        )
    }

    companion object {
        object RepoKey : CreationExtras.Key<WeatherRepository>
        object StoreKey : CreationExtras.Key<CityStore>

        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repo = this[RepoKey]
                    ?: error("WeatherRepository missing in CreationExtras")
                val store = this[StoreKey]
                    ?: error("CityStore missing in CreationExtras")
                WeatherViewModel(repo, store)
            }
        }
    }
}
