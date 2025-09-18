package com.example.weatherapp.domaine.model

data class Temperature(
    val current: Int,
    val high: Int,
    val low: Int,
    val unit: String = "°C"
)
