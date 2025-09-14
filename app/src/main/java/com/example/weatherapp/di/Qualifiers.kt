package com.example.weatherapp.di

import javax.inject.Qualifier
import kotlin.annotation.AnnotationRetention.BINARY

@Qualifier @Retention(BINARY)
annotation class WeatherRetrofit

@Qualifier @Retention(BINARY)
annotation class GeoRetrofit