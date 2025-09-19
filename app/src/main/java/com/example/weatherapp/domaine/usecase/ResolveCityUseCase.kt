package com.example.weatherapp.domaine.usecase

import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.domaine.model.City
import javax.inject.Inject



class ResolveCityUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(cityName: String): Result<City> {
        return try {
            val resolvedCity = weatherRepository.resolveCity(cityName)
            Result.success(
                City(
                    name = resolvedCity.displayName.substringBefore(",").trim(),
                    displayName = resolvedCity.displayName,
                    latitude = resolvedCity.lat,
                    longitude = resolvedCity.lon
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}