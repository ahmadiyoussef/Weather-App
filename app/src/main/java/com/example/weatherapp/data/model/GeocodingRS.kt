package com.example.weatherapp.data.model

data class GeocodingRS(
    val results: List<GeoCityRS>?
)

data class GeoCityRS(
    val id: Int?,
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val country: String?,
    val admin1: String?
)
