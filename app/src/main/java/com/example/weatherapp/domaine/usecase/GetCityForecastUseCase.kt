package com.example.weatherapp.domaine.usecase

import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.domaine.model.WeatherForecast
import com.example.weatherapp.domaine.model.toWeatherForecast

import javax.inject.Inject

class GetCityForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(cityName: String): Result<WeatherForecast> {
        return try {
            val resolvedCity = weatherRepository.resolveCity(cityName)
            val forecast = weatherRepository.getForecastAt(resolvedCity.lat, resolvedCity.lon)
            Result.success(forecast.toWeatherForecast(resolvedCity))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}