package com.example.weatherapp.data.repository

import com.example.weatherapp.data.remote.service.GeocodingService
import com.example.weatherapp.data.remote.service.WeatherService

class WeatherRepository(
    private val weather: WeatherService,
    private val geo: GeocodingService
) {
    data class ResolvedCity(
        val displayName: String,
        val lat: Double,
        val lon: Double
    )

    suspend fun resolveCity(name: String): ResolvedCity {
        val r = geo.searchCity(name).results?.firstOrNull()
            ?: error("City not found: $name")
        val display = listOfNotNull(r.name, r.admin1, r.country).joinToString(", ")
        return ResolvedCity(display, r.latitude ?: error("lat"), r.longitude ?: error("lon"))
    }

    suspend fun getForecastFor(name: String) = weather.getForecast(
        lat = resolveCity(name).lat,
        lon = resolveCity(name).lon
    )
}