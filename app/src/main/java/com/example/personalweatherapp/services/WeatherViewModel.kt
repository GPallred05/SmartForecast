package com.example.personalweatherapp.services

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ActivityImpact(
    val status: String = "",
    val message: String = "",
    val details: String = "",
    val reasons: List<String> = emptyList()
)

data class WeatherUiState(
    val isLoading: Boolean = false,
    val temperature: String = "",
    val condition: String = "",
    val exerciseImpact: ActivityImpact = ActivityImpact(),
    val commutingImpact: ActivityImpact = ActivityImpact(),
    val dogWalkingImpact: ActivityImpact = ActivityImpact(),
    val error: String? = null,
    val hourlyTemps: List<Double> = emptyList(),
    val hourlyCodes: List<Int> = emptyList(),
    val dailyMax: List<Double> = emptyList(),
    val dailyMin: List<Double> = emptyList(),
    val dailyCodes: List<Int> = emptyList(),
    val dailyDates: List<String> = emptyList()
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState

    fun loadWeatherForCurrentLocation() {
        viewModelScope.launch {
            _uiState.value = WeatherUiState(isLoading = true)

            try {
                val locationHelper = LocationHelper(getApplication())
                val location = locationHelper.getCurrentLocation()

                if (location == null) {
                    _uiState.value = WeatherUiState(error = "Could not get location")
                    return@launch
                }

                Log.d(
                    "WeatherDebug",
                    "Location: lat=${location.latitude}, lon=${location.longitude}"
                )

                val response = RetrofitInstance.api.getCurrentWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                val appPreferences = AppPreferences(getApplication())

                val exerciseMinTemp = appPreferences.exerciseMinTemp.first()
                val exerciseMaxTemp = appPreferences.exerciseMaxTemp.first()
                val exerciseMaxWind = appPreferences.exerciseMaxWind.first()

                val commutingMaxWind = appPreferences.commutingMaxWind.first()

                val dogWalkMinSafeTemp = appPreferences.dogWalkMinSafeTemp.first()
                val dogWalkMaxSafeTemp = appPreferences.dogWalkMaxSafeTemp.first()
                val dogWalkCautionMinTemp = appPreferences.dogWalkCautionMinTemp.first()
                val dogWalkCautionMaxTemp = appPreferences.dogWalkCautionMaxTemp.first()
                val dogWalkMaxWind = appPreferences.dogWalkMaxWind.first()

                val temperatureF = response.current.temperature_2m
                val windSpeed = response.current.wind_speed_10m
                val condition = mapWeatherCode(response.current.weather_code)
                val temp = "${temperatureF.toInt()}°"

                _uiState.value = WeatherUiState(
                    temperature = temp,
                    condition = condition,
                    exerciseImpact = outdoorExerciseImpact(
                        temperatureF = temperatureF,
                        windSpeed = windSpeed,
                        condition = condition,
                        minTemp = exerciseMinTemp,
                        maxTemp = exerciseMaxTemp,
                        maxWind = exerciseMaxWind
                    ),
                    commutingImpact = commutingImpact(
                        windSpeed = windSpeed,
                        condition = condition,
                        maxWind = commutingMaxWind
                    ),
                    dogWalkingImpact = dogWalkingImpact(
                        temperatureF = temperatureF,
                        windSpeed = windSpeed,
                        condition = condition,
                        minSafeTemp = dogWalkMinSafeTemp,
                        maxSafeTemp = dogWalkMaxSafeTemp,
                        cautionMinTemp = dogWalkCautionMinTemp,
                        cautionMaxTemp = dogWalkCautionMaxTemp,
                        maxWind = dogWalkMaxWind
                    ),
                    hourlyTemps = response.hourly.temperature_2m,
                    hourlyCodes = response.hourly.weather_code,
                    dailyMax = response.daily.temperature_2m_max,
                    dailyMin = response.daily.temperature_2m_min,
                    dailyCodes = response.daily.weather_code,
                    dailyDates = response.daily.time
                )
            } catch (e: Exception) {
                _uiState.value = WeatherUiState(
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }

    private fun outdoorExerciseImpact(
        temperatureF: Double,
        windSpeed: Double,
        condition: String,
        minTemp: Double,
        maxTemp: Double,
        maxWind: Double
    ): ActivityImpact {
        val notIdealReasons = mutableListOf<String>()
        val cautionReasons = mutableListOf<String>()

        if (isSevereOutdoorCondition(condition)) {
            notIdealReasons.add(
                "Current condition is $condition, which can make outdoor exercise unsafe or uncomfortable."
            )
        }

        if (temperatureF < minTemp) {
            cautionReasons.add(
                "Temperature is ${temperatureF.toInt()}°F, which is below your exercise cold limit of ${minTemp.toInt()}°F."
            )
        }

        if (temperatureF > maxTemp) {
            cautionReasons.add(
                "Temperature is ${temperatureF.toInt()}°F, which is above your exercise heat limit of ${maxTemp.toInt()}°F."
            )
        }

        if (windSpeed >= maxWind) {
            cautionReasons.add(
                "Wind speed is ${windSpeed.toInt()} mph, which meets or exceeds your exercise wind limit of ${maxWind.toInt()} mph."
            )
        }

        if (isMildOutdoorCondition(condition)) {
            cautionReasons.add(
                "Current condition is $condition, which may affect comfort during outdoor exercise."
            )
        }

        val allReasons = notIdealReasons + cautionReasons

        return when {
            notIdealReasons.isNotEmpty() -> ActivityImpact(
                status = "Not Ideal",
                message = if (allReasons.size > 1) {
                    "Multiple conditions may interfere."
                } else {
                    "Outdoor conditions may interfere."
                },
                details = allReasons.joinToString("\n"),
                reasons = allReasons
            )

            cautionReasons.isNotEmpty() -> ActivityImpact(
                status = "Use Caution",
                message = if (cautionReasons.size > 1) {
                    "Several conditions may affect comfort."
                } else {
                    "One condition may affect comfort."
                },
                details = allReasons.joinToString("\n"),
                reasons = allReasons
            )

            else -> ActivityImpact(
                status = "Good",
                message = "Conditions look favorable.",
                details = "No major weather concerns were found.",
                reasons = listOf(
                    "Weather, temperature, and wind are within your saved exercise settings."
                )
            )
        }
    }

    private fun commutingImpact(
        windSpeed: Double,
        condition: String,
        maxWind: Double
    ): ActivityImpact {
        val notIdealReasons = mutableListOf<String>()
        val cautionReasons = mutableListOf<String>()

        if (isSevereCommutingCondition(condition)) {
            notIdealReasons.add(
                "Current condition is $condition, which can reduce visibility, traction, or travel safety."
            )
        }

        if (isCautionCommutingCondition(condition)) {
            cautionReasons.add(
                "Current condition is $condition, which may require extra care while commuting."
            )
        }

        if (windSpeed >= maxWind) {
            cautionReasons.add(
                "Wind speed is ${windSpeed.toInt()} mph, which meets or exceeds your commuting wind limit of ${maxWind.toInt()} mph."
            )
        }

        val allReasons = notIdealReasons + cautionReasons

        return when {
            notIdealReasons.isNotEmpty() -> ActivityImpact(
                status = "Not Ideal",
                message = if (allReasons.size > 1) {
                    "Multiple travel issues may be present."
                } else {
                    "Travel conditions may be difficult."
                },
                details = allReasons.joinToString("\n"),
                reasons = allReasons
            )

            cautionReasons.isNotEmpty() -> ActivityImpact(
                status = "Use Caution",
                message = if (cautionReasons.size > 1) {
                    "Several travel conditions require care."
                } else {
                    "Travel conditions may require care."
                },
                details = allReasons.joinToString("\n"),
                reasons = allReasons
            )

            else -> ActivityImpact(
                status = "Good",
                message = "Conditions look favorable.",
                details = "No major commuting concerns were found.",
                reasons = listOf(
                    "Weather and wind are within your saved commuting settings."
                )
            )
        }
    }

    private fun dogWalkingImpact(
        temperatureF: Double,
        windSpeed: Double,
        condition: String,
        minSafeTemp: Double,
        maxSafeTemp: Double,
        cautionMinTemp: Double,
        cautionMaxTemp: Double,
        maxWind: Double
    ): ActivityImpact {
        val notIdealReasons = mutableListOf<String>()
        val cautionReasons = mutableListOf<String>()

        if (isSevereOutdoorCondition(condition)) {
            notIdealReasons.add(
                "Current condition is $condition, which may be unpleasant or unsafe for dog walking."
            )
        }

        if (temperatureF < minSafeTemp) {
            notIdealReasons.add(
                "Temperature is ${temperatureF.toInt()}°F, which is below your unsafe cold limit of ${minSafeTemp.toInt()}°F."
            )
        }

        if (temperatureF > maxSafeTemp) {
            notIdealReasons.add(
                "Temperature is ${temperatureF.toInt()}°F, which is above your unsafe heat limit of ${maxSafeTemp.toInt()}°F."
            )
        }

        if (temperatureF < cautionMinTemp && temperatureF >= minSafeTemp) {
            cautionReasons.add(
                "Temperature is ${temperatureF.toInt()}°F, which is below your caution cold setting of ${cautionMinTemp.toInt()}°F."
            )
        }

        if (temperatureF > cautionMaxTemp && temperatureF <= maxSafeTemp) {
            cautionReasons.add(
                "Temperature is ${temperatureF.toInt()}°F, which is above your caution heat setting of ${cautionMaxTemp.toInt()}°F."
            )
        }

        if (windSpeed >= maxWind) {
            cautionReasons.add(
                "Wind speed is ${windSpeed.toInt()} mph, which meets or exceeds your dog walking wind limit of ${maxWind.toInt()} mph."
            )
        }

        if (isMildOutdoorCondition(condition)) {
            cautionReasons.add(
                "Current condition is $condition, which may make the walk less comfortable."
            )
        }

        val allReasons = notIdealReasons + cautionReasons

        return when {
            notIdealReasons.isNotEmpty() -> ActivityImpact(
                status = "Not Ideal",
                message = if (allReasons.size > 1) {
                    "Multiple conditions may interfere."
                } else {
                    "Outdoor conditions may interfere."
                },
                details = allReasons.joinToString("\n"),
                reasons = allReasons
            )

            cautionReasons.isNotEmpty() -> ActivityImpact(
                status = "Use Caution",
                message = if (cautionReasons.size > 1) {
                    "Several conditions may affect comfort."
                } else {
                    "One condition may affect comfort."
                },
                details = allReasons.joinToString("\n"),
                reasons = allReasons
            )

            else -> ActivityImpact(
                status = "Good",
                message = "Conditions look favorable.",
                details = "No major dog walking concerns were found.",
                reasons = listOf(
                    "Weather, temperature, and wind are within your saved dog walking settings."
                )
            )
        }
    }

    private fun isSevereOutdoorCondition(condition: String): Boolean {
        return condition == "Moderate Drizzle" ||
                condition == "Dense Drizzle" ||
                condition == "Freezing Drizzle" ||
                condition == "Moderate Rain" ||
                condition == "Heavy Rain" ||
                condition == "Freezing Rain" ||
                condition == "Rain Showers" ||
                condition == "Heavy Rain Showers" ||
                condition == "Violent Rain Showers" ||
                condition == "Slight Snow" ||
                condition == "Moderate Snow" ||
                condition == "Heavy Snow" ||
                condition == "Snow Grains" ||
                condition == "Snow Showers" ||
                condition == "Heavy Snow Showers" ||
                condition == "Thunderstorm" ||
                condition == "Thunderstorm With Hail" ||
                condition == "Heavy Thunderstorm With Hail"
    }

    private fun isMildOutdoorCondition(condition: String): Boolean {
        return condition == "Foggy" ||
                condition == "Depositing Rime Fog" ||
                condition == "Light Drizzle" ||
                condition == "Light Rain" ||
                condition == "Cloudy" ||
                condition == "Overcast"
    }

    private fun isSevereCommutingCondition(condition: String): Boolean {
        return condition == "Depositing Rime Fog" ||
                condition == "Freezing Drizzle" ||
                condition == "Freezing Rain" ||
                condition == "Heavy Rain" ||
                condition == "Violent Rain Showers" ||
                condition == "Moderate Snow" ||
                condition == "Heavy Snow" ||
                condition == "Snow Grains" ||
                condition == "Heavy Snow Showers" ||
                condition == "Thunderstorm" ||
                condition == "Thunderstorm With Hail" ||
                condition == "Heavy Thunderstorm With Hail"
    }

    private fun isCautionCommutingCondition(condition: String): Boolean {
        return condition == "Foggy" ||
                condition == "Light Drizzle" ||
                condition == "Moderate Drizzle" ||
                condition == "Dense Drizzle" ||
                condition == "Light Rain" ||
                condition == "Moderate Rain" ||
                condition == "Rain Showers" ||
                condition == "Heavy Rain Showers" ||
                condition == "Slight Snow" ||
                condition == "Snow Showers"
    }

    private fun mapWeatherCode(code: Int): String {
        return when (code) {
            0 -> "Clear"
            1 -> "Mostly Clear"
            2 -> "Cloudy"
            3 -> "Overcast"

            45 -> "Foggy"
            48 -> "Depositing Rime Fog"

            51 -> "Light Drizzle"
            53 -> "Moderate Drizzle"
            55 -> "Dense Drizzle"
            56 -> "Freezing Drizzle"
            57 -> "Freezing Drizzle"

            61 -> "Light Rain"
            63 -> "Moderate Rain"
            65 -> "Heavy Rain"
            66 -> "Freezing Rain"
            67 -> "Freezing Rain"

            71 -> "Slight Snow"
            73 -> "Moderate Snow"
            75 -> "Heavy Snow"
            77 -> "Snow Grains"

            80 -> "Rain Showers"
            81 -> "Heavy Rain Showers"
            82 -> "Violent Rain Showers"

            85 -> "Snow Showers"
            86 -> "Heavy Snow Showers"

            95 -> "Thunderstorm"
            96 -> "Thunderstorm With Hail"
            99 -> "Heavy Thunderstorm With Hail"

            else -> "Unknown"
        }
    }
}