package com.example.weatherapp.ui.homeScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.local.CityStore
import com.example.weatherapp.domaine.usecase.GetCityForecastUseCase
import com.example.weatherapp.domaine.usecase.GetMultipleCitiesForecastUseCase
import com.example.weatherapp.domaine.usecase.SearchCitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import javax.inject.Inject


@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val getMultipleCitiesForecastUseCase: GetMultipleCitiesForecastUseCase,
    private val searchCitiesUseCase: SearchCitiesUseCase,
    private val getCityForecastUseCase: GetCityForecastUseCase,
    private val store: CityStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState
    private var currentSearch: String = ""
    private var searchJob: Job? = null
    private var baseTiles: List<WeatherCityUi> = emptyList()

    init {
        viewModelScope.launch {
            store.citiesFlow.collect { names ->
                if (names.isNotEmpty()) {
                    loadBaseTiles()
                } else {
                    _uiState.value = WeatherUiState.Data(
                        tiles = emptyList(),
                        isRefreshing = false,
                        search = ""
                    )
                }
            }
        }
    }

    fun refresh() {
        _uiState.update { state ->
            when (state) {
                is WeatherUiState.Data -> state.copy(isRefreshing = true)
                else -> WeatherUiState.Loading
            }
        }
        viewModelScope.launch {
            loadBaseTiles()
        }
    }

    fun retry() {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            loadBaseTiles()
        }
    }

    fun setQuery(q: String) {
        currentSearch = q
        searchJob?.cancel()

        val currentData = _uiState.value as? WeatherUiState.Data
        val refreshing = currentData?.isRefreshing ?: false

        if (q.isBlank()) {
            _uiState.value = WeatherUiState.Data(
                tiles = baseTiles,
                isRefreshing = refreshing,
                search = ""
            )
            return
        }

        val local = applyFilter(baseTiles, q)
        _uiState.value = WeatherUiState.Data(
            tiles = local,
            isRefreshing = refreshing,
            search = q
        )

        searchJob = viewModelScope.launch {
            delay(350)
            try {
                val searchResult = searchCitiesUseCase(q, limit = 3)
                if (searchResult.isSuccess) {
                    val cities = searchResult.getOrThrow()
                    val remoteTiles = coroutineScope {
                        cities.map { city ->
                            async {
                                val forecastResult = getCityForecastUseCase(city.displayName)
                                if (forecastResult.isSuccess) {
                                    val forecast = forecastResult.getOrThrow()
                                    WeatherCityUi(
                                        name = forecast.city.displayName,
                                        currentTempC = forecast.temperature.current,
                                        condition = forecast.condition.description,
                                        highC = forecast.temperature.high,
                                        lowC = forecast.temperature.low,
                                        isMyLocation = false,
                                        timeText = "now"
                                    )
                                } else {
                                    WeatherCityUi(
                                        name = city.displayName,
                                        currentTempC = 0,
                                        condition = "Unknown",
                                        highC = 0,
                                        lowC = 0,
                                        isMyLocation = false,
                                        timeText = "now"
                                    )
                                }
                            }
                        }.awaitAll()
                    }

                    val merged = (local + remoteTiles).distinctBy { it.name }
                    _uiState.update {
                        WeatherUiState.Data(
                            tiles = merged,
                            isRefreshing = false,
                            search = q
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    WeatherUiState.Data(
                        tiles = local,
                        isRefreshing = false,
                        search = q
                    )
                }
            }
        }
    }

    private suspend fun loadBaseTiles() {
        try {
            val result = getMultipleCitiesForecastUseCase()
            if (result.isSuccess) {
                baseTiles = result.getOrThrow().map { forecast ->
                    WeatherCityUi(
                        name = forecast.city.displayName,
                        currentTempC = forecast.temperature.current,
                        condition = forecast.condition.description,
                        highC = forecast.temperature.high,
                        lowC = forecast.temperature.low,
                        isMyLocation = false,
                        timeText = "now"
                    )
                }

                if (currentSearch.isBlank()) {
                    _uiState.value = WeatherUiState.Data(
                        tiles = baseTiles,
                        isRefreshing = false,
                        search = ""
                    )
                } else {
                    setQuery(currentSearch)
                }
            } else {
                _uiState.value = WeatherUiState.Error
            }
        } catch (e: Exception) {
            _uiState.value = WeatherUiState.Error
        }
    }

    private fun applyFilter(list: List<WeatherCityUi>, query: String): List<WeatherCityUi> {
        if (query.isBlank()) return list
        val q = query.lowercase(Locale.ROOT)
        return list.filter { it.name.lowercase(Locale.ROOT).contains(q) }
    }

    fun removeCity(name: String) = viewModelScope.launch {
        val canonical = name.substringBefore(",").trim()
        store.removeCity(canonical)
    }
}
