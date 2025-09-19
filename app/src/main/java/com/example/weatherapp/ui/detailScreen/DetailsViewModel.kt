package com.example.weatherapp.ui.detailScreen

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.local.CityStore
import com.example.weatherapp.domaine.model.City
import com.example.weatherapp.domaine.usecase.GetCityForecastUseCase
import com.example.weatherapp.domaine.usecase.ResolveCityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import javax.inject.Inject



@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val getCityForecastUseCase: GetCityForecastUseCase,
    private val resolveCityUseCase: ResolveCityUseCase,
    private val store: CityStore
) : ViewModel() {

    private val _ui = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val ui: StateFlow<DetailsUiState> = _ui

    private var lastCity: String? = null
    private var lastCityDomain: City? = null

    fun load(cityName: String) {
        lastCity = cityName
        _ui.value = DetailsUiState.Loading

        viewModelScope.launch {
            try {
                val resolveResult = resolveCityUseCase(cityName)

                if (resolveResult.isFailure) {
                    val shortName = cityName.substringBefore(",").trim()
                    val fallbackResult = resolveCityUseCase(shortName)

                    if (fallbackResult.isFailure) {
                        _ui.value = DetailsUiState.Error
                        return@launch
                    }
                    lastCityDomain = fallbackResult.getOrThrow()
                } else {
                    lastCityDomain = resolveResult.getOrThrow()
                }

                val cityToUse = lastCityDomain ?: run {
                    _ui.value = DetailsUiState.Error
                    return@launch
                }

                val forecastResult = getCityForecastUseCase(
                    cityToUse.latitude,
                    cityToUse.longitude,
                    cityToUse.displayName
                )

                if (forecastResult.isSuccess) {
                    val forecast = forecastResult.getOrThrow()

                    val detailsUi = WeatherDetailsUi(
                        cityName = forecast.city.displayName,
                        tempC = forecast.temperature.current,
                        humidityPct = forecast.humidity,
                        windMS = forecast.windSpeed,
                        pressureHpa = forecast.pressure
                    )

                    val canonical = canonicalName(cityToUse.displayName)
                    val saved = store.citiesFlow.first()
                        .any { it.equals(canonical, ignoreCase = true) }

                    _ui.value = DetailsUiState.Data(details = detailsUi, isInList = saved)
                } else {
                    _ui.value = DetailsUiState.Error
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _ui.value = DetailsUiState.Error
            }
        }
    }


    fun addCurrentCity() {
        val city = lastCityDomain ?: return
        viewModelScope.launch {
            val canonical = canonicalName(city.displayName)
            store.addCity(canonical)
            val currentState = _ui.value
            if (currentState is DetailsUiState.Data) {
                _ui.value = currentState.copy(isInList = true)
            }
        }
    }

    fun reload() {
        lastCity?.let { load(it) }
    }

    private fun canonicalName(display: String): String {
        return display.substringBefore(",").trim()
    }
}