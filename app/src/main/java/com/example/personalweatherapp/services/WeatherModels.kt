package com.example.personalweatherapp.services

// Full response returned by API
data class WeatherResponse(
    val current: CurrentWeather,
    val hourly: HourlyWeather,
    val daily: DailyWeather
)

// Stores current weather data from API
data class CurrentWeather(
    val temperature_2m: Double,
    val weather_code: Int,
    val wind_speed_10m: Double
)

// Stores hourly weather from API
data class HourlyWeather(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val weather_code: List<Int>
)

// Stores daily weather from API
data class DailyWeather(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val weather_code: List<Int>
)