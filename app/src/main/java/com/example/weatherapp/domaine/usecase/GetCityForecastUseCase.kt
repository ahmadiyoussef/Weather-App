package com.example.weatherapp.domaine.usecase


import com.example.weatherapp.data.model.ResolvedCity
import com.example.weatherapp.data.model.toWeatherForecast
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.domaine.model.WeatherForecast



import javax.inject.Inject

class GetCityForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(cityName: String): Result<WeatherForecast> {
        return try {
            val resolvedCity = weatherRepository.resolveCity(cityName)
            val forecast = weatherRepository.getForecastAt(resolvedCity.lat, resolvedCity.lon)
            val weatherForecast = forecast.toWeatherForecast(resolvedCity)
            Result.success(weatherForecast)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend operator fun invoke(lat: Double, lon: Double, cityName: String): Result<WeatherForecast> {
        return try {
            val forecast = weatherRepository.getForecastAt(lat, lon)
            val resolvedCity = ResolvedCity(cityName, lat, lon)
            val weatherForecast = forecast.toWeatherForecast(resolvedCity)
            Result.success(weatherForecast)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}