package com.example.weatherapp

import android.app.Application
import com.example.weatherapp.di.AppDI

class WeatherApp : Application() {
        override fun onCreate() {
            super.onCreate()
           AppDI.init(this)
        }
}