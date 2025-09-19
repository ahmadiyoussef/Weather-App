package com.example.weatherapp.domaine.usecase

import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.domaine.model.City

import javax.inject.Inject

class SearchCitiesUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(query: String, limit: Int = 5): Result<List<City>> {
        return try {
            val resolvedCities = weatherRepository.searchCities(query, limit)
            Result.success(resolvedCities.map { resolvedCity ->
                City(
                    name = resolvedCity.displayName.substringBefore(",").trim(),
                    displayName = resolvedCity.displayName,
                    latitude = resolvedCity.lat,
                    longitude = resolvedCity.lon
                )
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}