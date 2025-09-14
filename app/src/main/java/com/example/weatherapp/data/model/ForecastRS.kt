package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class ForecastRS(
    @SerializedName("current") val current: CurrentRS?,
    @SerializedName("daily")   val daily: DailyRS?
)

data class CurrentRS(
    val time: String?,
    @SerializedName("temperature_2m") val temperatureC: Double?,
    @SerializedName("weather_code")   val weatherCode: Int?,
    @SerializedName("relative_humidity_2m") val humidity: Double?,
    @SerializedName("wind_speed_10m")       val windSpeed: Double?,
    @SerializedName("surface_pressure")     val surfacePressure: Double?
)



data class DailyRS(
    val time: List<String>?,
    @SerializedName("weather_code") val weatherCode: List<Int>?,
    @SerializedName("temperature_2m_max") val tMax: List<Double>?,
    @SerializedName("temperature_2m_min") val tMin: List<Double>?
)