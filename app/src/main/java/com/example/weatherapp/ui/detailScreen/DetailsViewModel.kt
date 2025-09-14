package com.example.weatherapp.ui.detailScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.local.CityStore
import com.example.weatherapp.data.model.toDetailsUi
import com.example.weatherapp.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import javax.inject.Inject


@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val repo: WeatherRepository,
    private val store: CityStore
): ViewModel() {

    private val _ui = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val ui: StateFlow<DetailsUiState> = _ui

    private var lastCity: String? = null
    private var lastResolved: WeatherRepository.ResolvedCity? = null

    fun load(cityName: String) {
        lastCity = cityName
        _ui.value = DetailsUiState.Loading
        viewModelScope.launch {
            try {
                val resolved = try {
                    repo.resolveCity(cityName)
                } catch (e: Exception) {
                    val short = cityName.substringBefore(",").trim()
                    repo.resolveCity(short)
                }
                lastResolved = resolved

                val forecast = repo.getForecastAt(resolved.lat, resolved.lon)
                val detailsUi = forecast.toDetailsUi(resolved.displayName)

                val canonical = canonicalName(resolved.displayName)
                val saved = store.citiesFlow.first()
                    .any { it.equals(canonical, ignoreCase = true) }

                _ui.value = DetailsUiState.Data(details = detailsUi, isInList = saved)
            } catch (e: Exception) {
                _ui.value = DetailsUiState.Error
            }
        }
    }

    fun addCurrentCity() {
        val resolved = lastResolved ?: return
        viewModelScope.launch {
            val canonical = canonicalName(resolved.displayName)
            store.addCity(canonical)
            val cur = _ui.value
            if (cur is DetailsUiState.Data) {
                _ui.value = cur.copy(isInList = true)
            }
        }
    }

    fun reload() { lastCity?.let { load(it) } }

    private fun canonicalName(display: String): String =
        display.substringBefore(",").trim()




}
