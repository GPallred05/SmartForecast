package com.example.personalweatherapp.services

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object RetrofitInstance {

    /*
        Base URL for Open-Meteo
        The endpoint path in WeatherApiService is added to this base URL
     */
    private const val BASE_URL = "https://api.open-meteo.com/"

    /*
        Creates the WeatherApiService, lazily
        Only built th first time API is used, after that, the same instance is reused
     */
    val api: WeatherApiService by lazy {
        Retrofit.Builder()
            // Sets the root API URL
            .baseUrl(BASE_URL)

            // Adds Gson so Retrofit can convert JSON into Kotlin data classes
            .addConverterFactory(GsonConverterFactory.create())

            // Builds the Retrofit instance
            .build()

            // Creates an implementation of the WeatherApiService interface
            .create(WeatherApiService::class.java)
    }
}