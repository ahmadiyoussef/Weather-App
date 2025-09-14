package com.example.weatherapp.ui.detailScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.weatherapp.data.model.toDetailsUi
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val repo: WeatherRepository
) : ViewModel() {

    private val _ui = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val ui: StateFlow<DetailsUiState> = _ui

    private var lastCity: String? = null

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

                val forecast = repo.getForecastAt(resolved.lat, resolved.lon)
                _ui.value = DetailsUiState.Data(forecast.toDetailsUi(resolved.displayName))
            } catch (e: Exception) {
                android.util.Log.e("DetailsVM", "load failed for $cityName", e)
                _ui.value = DetailsUiState.Error
            }
        }
    }

    fun reload() {
        lastCity?.let { load(it) }
    }

    companion object {
        object RepoKey : CreationExtras.Key<WeatherRepository>

        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repo = this[RepoKey] ?: error("WeatherRepository missing in CreationExtras")
                DetailsViewModel(repo)
            }
        }
    }
}