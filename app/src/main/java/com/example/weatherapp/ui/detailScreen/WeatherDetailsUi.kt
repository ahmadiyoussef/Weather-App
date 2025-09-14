package com.example.weatherapp.ui.detailScreen

import com.example.weatherapp.data.model.ForecastRS

data class WeatherDetailsUi(
    val cityName: String,
    val tempC: Int,
    val humidityPct: Int,
    val windMS: Double,
    val pressureHpa: Double
)

fun ForecastRS.toDetailsUi(cityName: String) = WeatherDetailsUi(
    cityName = cityName,
    tempC = current?.temperatureC?.toInt() ?: 0,
    humidityPct = current?.humidity?.toInt() ?: 0,
    windMS = current?.windSpeed ?: 0.0,
    pressureHpa = current?.surfacePressure ?: 0.0
)
