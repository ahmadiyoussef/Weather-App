package com.example.weatherapp.domaine.usecase

import com.example.weatherapp.data.model.toCity
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.domaine.model.City
import javax.inject.Inject



class ResolveCityUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(cityName: String): Result<City> {
        return try {
            val resolvedCity = weatherRepository.resolveCity(cityName)
            Result.success(resolvedCity.toCity())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}