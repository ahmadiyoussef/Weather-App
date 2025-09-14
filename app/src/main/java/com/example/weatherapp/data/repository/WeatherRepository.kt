package com.example.weatherapp.data.repository

import com.example.weatherapp.data.remote.service.GeocodingService
import com.example.weatherapp.data.remote.service.WeatherService
import javax.inject.Inject

class WeatherRepository @Inject constructor(
    private val weather: WeatherService,
    private val geo: GeocodingService
)
{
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



    suspend fun searchCities(query: String, limit: Int = 5): List<ResolvedCity> {
        val rs = geo.searchCity(query, count = limit).results.orEmpty()
        return rs.mapNotNull { r ->
            val lat = r.latitude ?: return@mapNotNull null
            val lon = r.longitude ?: return@mapNotNull null
            val display = listOfNotNull(r.name, r.admin1, r.country).joinToString(", ")
            ResolvedCity(display, lat, lon)
        }
    }

    suspend fun getForecastAt(lat: Double, lon: Double) =
        weather.getForecast(lat, lon)


    suspend fun getForecastFor(name: String) =
        weather.getForecast(lat = resolveCity(name).lat, lon = resolveCity(name).lon)
}