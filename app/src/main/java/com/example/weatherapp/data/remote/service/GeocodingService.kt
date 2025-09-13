package com.example.weatherapp.data.remote.service

import com.example.weatherapp.data.model.GeocodingRS
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingService {

        @GET("v1/search")
        suspend fun searchCity(
            @Query("name") name: String,
            @Query("count") count: Int = 1,
            @Query("language") lang: String = "en",
            @Query("format") format: String = "json"
        ): GeocodingRS
}

