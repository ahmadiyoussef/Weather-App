package com.example.weatherapp.domaine.model

data class WeatherForecast(
    val city: City,
    val temperature: Temperature,
    val condition: WeatherCondition,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val timestamp: Long = System.currentTimeMillis()
)
