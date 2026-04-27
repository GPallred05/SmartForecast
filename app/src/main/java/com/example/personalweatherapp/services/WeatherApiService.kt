package com.example.personalweatherapp.services

import retrofit2.http.GET
import retrofit2.http.Query

// This is th eHTTPS request used by RetroFit
interface WeatherApiService {

    // Requests current weather, hourly, and daily weather data
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,

        @Query("current")
        current: String =
            "temperature_2m,weather_code,wind_speed_10m",

        @Query("hourly")
        hourly: String =
            "temperature_2m,weather_code",

        @Query("daily")
        daily: String =
            "weather_code,temperature_2m_max,temperature_2m_min",

        @Query("temperature_unit")
        temperatureUnit: String = "fahrenheit",

        @Query("timezone")
        timezone: String = "auto"

    ): WeatherResponse
}