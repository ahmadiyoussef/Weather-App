package com.example.weatherapp.data.remote.service

import com.example.weatherapp.data.model.ForecastRS
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherService {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String =
            "temperature_2m,weather_code,relative_humidity_2m,wind_speed_10m,surface_pressure",
        @Query("daily") daily: String =
            "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("forecast_days") days: Int = 5,
        @Query("timezone") tz: String = "auto"
    ): ForecastRS
}