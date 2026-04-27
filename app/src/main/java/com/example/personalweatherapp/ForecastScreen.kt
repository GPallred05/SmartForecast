package com.example.personalweatherapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.personalweatherapp.services.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private val SkyDeep = Color(0xFF0A1929)
private val SkyMid = Color(0xFF0D3B6E)
private val SkyLight = Color(0xFF1565C0)

private val CardDark = Color(0xFF112240)
private val CardAccent = Color(0xFF1A4A8A)

private val CyanBright = Color(0xFF00E5FF)
private val CyanSoft = Color(0xFF4FC3F7)

private val TextPrimary = Color.White
private val TextSecondary = Color(0xFFB0C4DE)
private val TextDim = Color(0xFF7A9CC4)

private val AlertYellow = Color(0xFFFFD54F)

/*
    ForecastScreen shows detailed weather information.

    it gives:
    - Current weather
    - Hourly and weekyl forecasts
    - Weather alerts

    Data comes from WeatherViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(
    navController: NavHostController
) {
    //  Creates or retrieves shared WeatherViewModel.
    val vm: WeatherViewModel = viewModel()

    /*
        Collects UI state from ViewModel.
        Automatically updates screen when state changes.
     */
    val uiState by vm.uiState.collectAsState()

    // Loads weather data when this screen opens.
    LaunchedEffect(Unit) {
        vm.loadWeatherForCurrentLocation()
    }

    // Checks whether hourly forecast data exists.
    val hasHourlyData =
        uiState.hourlyTemps.isNotEmpty() &&
                uiState.hourlyCodes.isNotEmpty()

    // Checks whether daily forecast data exists.
    val hasDailyData =
        uiState.dailyMax.isNotEmpty() &&
                uiState.dailyMin.isNotEmpty() &&
                uiState.dailyCodes.isNotEmpty() &&
                uiState.dailyDates.isNotEmpty()
    Scaffold(
        containerColor = Color.Transparent,

        topBar = {

            CenterAlignedTopAppBar(

                // TItle
                title = {
                    Text(
                        text = "Forecast",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },

                // Back button, goes to home screen
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = CyanBright
                        )
                    }
                },
                colors =
                    TopAppBarDefaults
                        .centerAlignedTopAppBarColors(
                            containerColor = SkyDeep
                        )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SkyDeep,
                            SkyMid,
                            SkyLight
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp)
                    .verticalScroll(
                        rememberScrollState()
                    )
            ) {
                // Loading spinner icon while waiting on API call
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),

                        contentAlignment =
                            Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CyanBright
                        )
                    }
                }

                // Error card if something goes weong
                if (uiState.error != null) {

                    ForecastCard(
                        title = "Error",
                        value =
                            uiState.error
                                ?: "Unknown error"
                    )

                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )
                }
                // Section for current weather
                ForecastSectionTitle(
                    "Current Conditions"
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                ForecastCard(
                    title =
                        uiState.condition.ifBlank {
                            "--"
                        },

                    value =
                        uiState.temperature.ifBlank {
                            "--"
                        }
                )

                Spacer(
                    modifier =
                        Modifier.height(28.dp)
                )
                // Section for hourly weather
                ForecastSectionTitle(
                    "Hourly Forecast"
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                if (hasHourlyData) {

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        // Card for the current hour
                        SmallForecastCard(
                            modifier =
                                Modifier.weight(1f),

                            timeLabel = "Now",

                            temp =
                                formatTemp(
                                    uiState.hourlyTemps
                                        .getOrNull(0)
                                ),

                            condition =
                                mapWeatherCode(
                                    uiState.hourlyCodes
                                        .getOrNull(0)
                                )
                        )

                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )
                        // Card for the next hour (+1)
                        SmallForecastCard(
                            modifier =
                                Modifier.weight(1f),

                            timeLabel = "+1 Hr",

                            temp =
                                formatTemp(
                                    uiState.hourlyTemps
                                        .getOrNull(1)
                                ),

                            condition =
                                mapWeatherCode(
                                    uiState.hourlyCodes
                                        .getOrNull(1)
                                )
                        )

                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )

                        // Card for the next 2 hours (+2)
                        SmallForecastCard(
                            modifier =
                                Modifier.weight(1f),

                            timeLabel = "+2 Hr",

                            temp =
                                formatTemp(
                                    uiState.hourlyTemps
                                        .getOrNull(2)
                                ),

                            condition =
                                mapWeatherCode(
                                    uiState.hourlyCodes
                                        .getOrNull(2)
                                )
                        )
                    }

                } else {

                    EmptyForecastCard(
                        "Hourly forecast data is not available yet."
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(28.dp)
                )
                // Section for the weekly weather
                ForecastSectionTitle(
                    "Weekly Forecast"
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                if (hasDailyData) {

                    WeeklyForecastCard(
                        dates = uiState.dailyDates,
                        highs = uiState.dailyMax,
                        lows = uiState.dailyMin,
                        codes = uiState.dailyCodes
                    )

                } else {

                    EmptyForecastCard(
                        "Weekly forecast data is not available yet."
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(28.dp)
                )
                // Section for alerts
                ForecastSectionTitle(
                    "Weather Alerts"
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                WeatherAlertsCard(
                    highs = uiState.dailyMax,
                    lows = uiState.dailyMin,
                    codes = uiState.dailyCodes
                )

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )
            }
        }
    }
}

// Reusable seciton title text
@Composable
fun ForecastSectionTitle(
    title: String
) {
    Text(
        text = title,
        color = TextPrimary,
        style =
            MaterialTheme
                .typography
                .titleLarge,
        fontWeight = FontWeight.Bold
    )
}

// Large card for current weather and errors
@Composable
fun ForecastCard(
    title: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor = CardAccent
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
    ) {

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {

            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text = value,
                color = CyanBright,
                style =
                    MaterialTheme
                        .typography
                        .headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Card is shown when forecast data in unavailable
@Composable
fun EmptyForecastCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor = CardDark
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
    ) {

        Text(
            text = message,
            color = TextSecondary,
            modifier =
                Modifier.padding(18.dp)
        )
    }
}

// Small forecast cards used in hourly section.
@Composable
fun SmallForecastCard(
    modifier: Modifier = Modifier,
    timeLabel: String,
    temp: String,
    condition: String
) {
    Card(
        modifier =
            modifier.height(140.dp),

        shape = RoundedCornerShape(20.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            ),

        colors =
            CardDefaults.cardColors(
                containerColor = CardAccent
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.Center
        ) {

            Text(
                text = timeLabel,
                color = TextSecondary,
                fontWeight =
                    FontWeight.SemiBold
            )

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            WeatherIcon(condition)

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Text(
                text = temp,
                color = TextPrimary,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = condition,
                color = TextSecondary,
                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )
        }
    }
}

// SHows the 7 day weekly forecast card
@Composable
fun WeeklyForecastCard(
    dates: List<String>,
    highs: List<Double>,
    lows: List<Double>,
    codes: List<Int>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor = CardDark
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            // Use up to only 7 rows without it looking weird
            val count =
                minOf(
                    7,
                    dates.size,
                    highs.size,
                    lows.size,
                    codes.size
                )

            repeat(count) { index ->

                WeeklyForecastRow(
                    day =
                        when (index) {
                            0 -> "Today"
                            1 -> "Tomorrow"
                            else ->
                                formatDateLabel(
                                    dates[index]
                                )
                        },

                    temp =
                        formatHighLow(
                            highs[index],
                            lows[index]
                        ),

                    condition =
                        mapWeatherCode(
                            codes[index]
                        )
                )

                // Divider
                if (index < count - 1) {
                    ForecastDivider()
                }
            }
        }
    }
}

// One row in weekly forecast list
@Composable
fun WeeklyForecastRow(
    day: String,
    temp: String,
    condition: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text = day,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = condition,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = temp,
            fontWeight =
                FontWeight.SemiBold,
            color = CyanSoft,
            modifier = Modifier.weight(1f)
        )
    }
}

// Weather alert summary card
@Composable
fun WeatherAlertsCard(
    highs: List<Double>,
    lows: List<Double>,
    codes: List<Int>
) {

    // Builds alerts list from forecast data.
    val alerts =
        buildWeatherAlerts(
            highs,
            lows,
            codes
        )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor = CardDark
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            if (alerts.isEmpty()) {

                Text(
                    text =
                        "No major weather alerts for the week.",
                    color = TextSecondary,
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )

            } else {

                alerts.forEachIndexed { index, alert ->

                    WeatherAlertRow(alert)

                    if (index < alerts.lastIndex) {
                        ForecastDivider()
                    }
                }
            }
        }
    }
}

// Single alert row
@Composable
fun WeatherAlertRow(
    alert: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {

        Icon(
            imageVector =
                Icons.Default.Warning,
            contentDescription =
                "Weather Alert",
            tint = AlertYellow
        )

        Spacer(
            modifier =
                Modifier.width(10.dp)
        )

        Text(
            text = alert,
            color = TextSecondary,
            style =
                MaterialTheme
                    .typography
                    .bodyMedium
        )
    }
}

// Divider
@Composable
fun ForecastDivider() {
    HorizontalDivider(
        modifier =
            Modifier.padding(vertical = 8.dp),

        color =
            TextDim.copy(alpha = 0.35f)
    )
}

// Chooses certain icon based on conditions
@Composable
private fun WeatherIcon(
    condition: String
) {
    val icon =
        when (condition) {
            "Clear" ->
                Icons.Default.WbSunny

            "Cloudy",
            "Foggy",
            "Unknown" ->
                Icons.Default.Cloud

            "Rainy" ->
                Icons.Default.WaterDrop

            "Snowy" ->
                Icons.Default.AcUnit

            "Stormy" ->
                Icons.Default.Thunderstorm

            else ->
                Icons.Default.Cloud
        }

    Icon(
        imageVector = icon,
        contentDescription = condition,
        tint = CyanBright
    )
}

// Creates the alert message from weekly forecast
private fun buildWeatherAlerts(
    highs: List<Double>,
    lows: List<Double>,
    codes: List<Int>
): List<String> {

    val alerts = mutableListOf<String>()

    if (codes.any { mapWeatherCode(it) == "Stormy" }) {
        alerts.add("Stormy weather may occur this week.")
    }

    if (codes.any { mapWeatherCode(it) == "Snowy" }) {
        alerts.add("Snowy conditions may affect outdoor activity.")
    }

    if (codes.any { mapWeatherCode(it) == "Rainy" }) {
        alerts.add("Rain is possible during the forecast period.")
    }

    if (highs.any { it >= 90.0 }) {
        alerts.add("High temperatures may make outdoor activity uncomfortable.")
    }

    if (lows.any { it <= 32.0 }) {
        alerts.add("Freezing temperatures are possible this week.")
    }

    return alerts
}

// Formats temp
private fun formatTemp(
    temp: Double?
): String {
    return if (temp == null) {
        "--"
    } else {
        "${temp.toInt()}°F"
    }
}

// Formats the high / low temp pair
private fun formatHighLow(
    high: Double?,
    low: Double?
): String {
    return if (high == null || low == null) {
        "--"
    } else {
        "${high.toInt()}° / ${low.toInt()}°"
    }
}

// Converts yyyy-MM-dd into short day label
private fun formatDateLabel(
    date: String?
): String {

    if (date.isNullOrBlank()) return "Day"

    return try {

        val inputFormat =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            )

        val outputFormat =
            SimpleDateFormat(
                "EEE",
                Locale.US
            )

        val parsedDate =
            inputFormat.parse(date)

        if (parsedDate != null) {
            outputFormat.format(parsedDate)
        } else {
            date
        }

    } catch (_: Exception) {
        date
    }
}

// Converts API weather codes into readable labels
private fun mapWeatherCode(
    code: Int?
): String {
    return when (code) {

        // 0 is a clear sky
        0 -> "Clear"

        // 1 - 3 is foggy conditions.
        // 1 is mostly clear
        1 -> "Mostly Clear"

        // 2 and 3 are cloudy
        2 -> "Cloudy"
        3 -> "Overcast"

        // 45 and 48 are foggy
        45, 48 -> "Foggy"

        // All these are some kind of drizzle
        51 -> "Light Drizzle"
        53 -> "Moderate Drizzle"
        55 -> "Dense Drizzle"
        56, 57 -> "Freezing Drizzle"

        // All these are some kind of rain
        61 -> "Light Rain"
        63 -> "Moderate Rain"
        65 -> "Heavy Rain"
        66, 67 -> "Freezing Rain"
        80 -> "Rain Showers"
        81 -> "Heavy Rain Showers"
        82 -> "Violent Rain Showers"

        // All these are some kind of snow
        71 -> "Slight Snow"
        73 -> "Moderate Snow"
        75 -> "Heavy Snow"
        77 -> "Snow Grains"
        85 -> "Snow Showers"
        86 -> "Heavy Snow Showers"

        // Thunderstorms
        95 -> "Thunderstorm"
        96 -> "Thunderstorm With Hail"
        99 -> "Heavy Thunderstorm With Hail"

        // Fallback for unknown weather codes
        else -> "Unknown"
    }
}