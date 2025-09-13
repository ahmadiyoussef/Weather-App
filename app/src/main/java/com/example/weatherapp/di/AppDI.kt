package com.example.weatherapp.di

import android.app.Application
import com.example.weatherapp.ManualDI
import com.example.weatherapp.data.local.CityStore
import com.example.weatherapp.data.repository.WeatherRepository

object AppDI {
    lateinit var app: Application
        private set

    fun init(app: Application) { this.app = app }

    val cityStore by lazy { CityStore(app) }
    val weatherRepository by lazy { WeatherRepository(ManualDI.weatherService, ManualDI.geocodingService) }


}