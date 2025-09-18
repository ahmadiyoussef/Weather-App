package com.example.weatherapp.domaine.usecase

import com.example.weatherapp.data.local.CityStore
import com.example.weatherapp.data.model.toWeatherForecast
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.domaine.model.WeatherForecast
import kotlinx.coroutines.flow.first

import javax.inject.Inject

class GetMultipleCitiesForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val cityStore: CityStore
) {
    suspend operator fun invoke(): Result<List<WeatherForecast>> {
        return try {
            val cityNames = cityStore.citiesFlow.first()
            val forecasts = cityNames.map { cityName ->
                val resolvedCity = weatherRepository.resolveCity(cityName)
                val forecast = weatherRepository.getForecastAt(resolvedCity.lat, resolvedCity.lon)
                forecast.toWeatherForecast(resolvedCity)
            }
            Result.success(forecasts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}