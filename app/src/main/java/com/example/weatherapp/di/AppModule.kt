package com.example.weatherapp.di


import android.content.Context
import com.example.weatherapp.data.local.CityStore
import com.example.weatherapp.data.remote.service.GeocodingService
import com.example.weatherapp.data.remote.service.WeatherService
import com.example.weatherapp.data.repository.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun providesOkHttp(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    @Singleton
    @Provides
    @WeatherRetrofit
    fun providesWeatherRetrofit(okHttp: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Singleton
    @Provides
    @GeoRetrofit
    fun providesGeoRetrofit(okHttp: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Singleton
    @Provides
    fun providesWeatherService(@WeatherRetrofit retrofit: Retrofit): WeatherService =
        retrofit.create(WeatherService::class.java)

    @Singleton
    @Provides
    fun providesGeocodingService(@GeoRetrofit retrofit: Retrofit): GeocodingService =
        retrofit.create(GeocodingService::class.java)


    @Singleton
    @Provides
    fun provideWeatherRepository(
        weather: WeatherService,
        geo: GeocodingService
    ) = WeatherRepository(weather, geo)

    @Singleton
    @Provides
    fun provideCityStore(
        @ApplicationContext context: Context
    ) = CityStore(context)


}