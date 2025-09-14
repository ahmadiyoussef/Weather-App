package com.example.weatherapp.data.model

import com.example.weatherapp.ui.detailScreen.WeatherDetailsUi
import com.example.weatherapp.ui.homeScreen.WeatherCityUi


private fun codeToState(code: Int?): String = when (code) {
    0 -> "Sunny"
    1,2,3 -> "Partly cloudy"
    45,48 -> "Foggy"
    51,53,55,61,63,65 -> "Rainy"
    71,73,75 -> "Snowy"
    95,96,99 -> "Thunderstorm"
    else -> "Cloudy"
}

fun ForecastRS.toWeatherCityUi(displayName: String): WeatherCityUi {
    val todayIdx = 0
    val hi = daily?.tMax?.getOrNull(todayIdx)?.toInt() ?: 0
    val lo = daily?.tMin?.getOrNull(todayIdx)?.toInt() ?: 0
    val temp = current?.temperatureC?.toInt() ?: 0
    val cond = codeToState(current?.weatherCode)
    return WeatherCityUi(
        name = displayName,
        currentTempC = temp,
        condition = cond,
        highC = hi,
        lowC = lo,
        isMyLocation = false,
        timeText = "now"
    )
}


fun ForecastRS.toDetailsUi(cityName: String) = WeatherDetailsUi(
    cityName = cityName,
    tempC = current?.temperatureC?.toInt() ?: 0,
    humidityPct = current?.humidity?.toInt() ?: current?.humidity?.toInt() ?: 0,
    windMS = current?.windSpeed ?: 0.0,
    pressureHpa = current?.surfacePressure ?: 0.0
)