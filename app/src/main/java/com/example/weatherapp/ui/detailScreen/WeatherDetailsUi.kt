package com.example.weatherapp.ui.detailScreen

data class WeatherDetailsUi(
    val cityName: String,
    val tempC: Int,
    val humidityPct: Int,
    val windMS: Double,
    val pressureHpa: Double
)
