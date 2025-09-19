package com.example.weatherapp.data.model



import com.example.weatherapp.domaine.model.City
import com.example.weatherapp.domaine.model.Temperature
import com.example.weatherapp.domaine.model.WeatherCondition
import com.example.weatherapp.domaine.model.WeatherForecast



 fun ForecastRS.toWeatherForecast(resolvedCity: ResolvedCity): WeatherForecast {
    return WeatherForecast(
        city = City(
            name = resolvedCity.displayName.substringBefore(",").trim(),
            displayName = resolvedCity.displayName,
            latitude = resolvedCity.lat,
            longitude = resolvedCity.lon
        ),
        temperature = Temperature(
            current = current?.temperatureC?.toInt() ?: 0,
            high = daily?.tMax?.getOrNull(0)?.toInt() ?: 0,
            low = daily?.tMin?.getOrNull(0)?.toInt() ?: 0
        ),
        condition = WeatherCondition(
            code = current?.weatherCode ?: 0,
            description = codeToDescription(current?.weatherCode)
        ),
        humidity = current?.humidity?.toInt() ?: 0,
        windSpeed = current?.windSpeed ?: 0.0,
        pressure = current?.surfacePressure ?: 0.0
    )
}


 fun codeToDescription(code: Int?): String {
    return when (code) {
        0 -> "Clear sky"
        1, 2, 3 -> "Partly cloudy"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rainy"
        71, 73, 75 -> "Snowy"
        95, 96, 99 -> "Thunderstorm"
        else -> "Cloudy"
    }
}





