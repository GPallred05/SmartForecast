package com.example.personalweatherapp

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.personalweatherapp.services.ActivityImpact
import com.example.personalweatherapp.services.AppPreferences
import com.example.personalweatherapp.services.WeatherUiState
import com.example.personalweatherapp.services.WeatherViewModel
import kotlinx.coroutines.launch

private val SkyDeep = Color(0xFF0A1929)
private val SkyMid = Color(0xFF0D3B6E)
private val SkyLight = Color(0xFF1565C0)

private val CardDark = Color(0xFF112240)
private val CardAccent = Color(0xFF1A4A8A)

private val CyanBright = Color(0xFF00E5FF)
private val CyanSoft = Color(0xFF4FC3F7)

private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFFB0C4DE)
private val TextDim = Color(0xFF7A9CC4)

private val ErrorRed = Color(0xFFFF5252)
private val GoodGreen = Color(0xFF69F0AE)
private val CautionYellow = Color(0xFFFFD54F)

private sealed class ActivitySlot {
    object Exercise : ActivitySlot()
    object Commuting : ActivitySlot()
    object DogWalking : ActivitySlot()
    object Preferences : ActivitySlot()
}

private enum class HomeTourStep {
    AllowLocation,
    Temperature,
    FirstActivity,
    Preferences
}

private val ActivitySlot.label: String
    get() = when (this) {
        is ActivitySlot.Exercise -> "Exercise"
        is ActivitySlot.Commuting -> "Commuting"
        is ActivitySlot.DogWalking -> "Dog Walking"
        is ActivitySlot.Preferences -> "Preferences"
    }

@Composable
fun HomeScreen(
    navController: NavHostController,
    appPreferences: AppPreferences
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val weatherViewModel: WeatherViewModel = viewModel()
    val uiState by weatherViewModel.uiState.collectAsState()

    val userName by appPreferences.userName.collectAsState(initial = "")
    val showExercise by appPreferences.activityExercise.collectAsState(initial = false)
    val showCommuting by appPreferences.activityCommuting.collectAsState(initial = false)
    val showDogWalking by appPreferences.activityDogWalking.collectAsState(initial = false)
    val hasCompletedHomeTour by appPreferences.hasCompletedHomeTour.collectAsState(initial = null)

    val activitySlots = buildList {
        if (showExercise) add(ActivitySlot.Exercise)
        if (showCommuting) add(ActivitySlot.Commuting)
        if (showDogWalking) add(ActivitySlot.DogWalking)
        add(ActivitySlot.Preferences)
    }

    val firstActivitySlot = activitySlots.firstOrNull { it !is ActivitySlot.Preferences }

    var expandedActivity by remember { mutableStateOf<ActivitySlot?>(null) }
    var tourStep by remember { mutableStateOf<HomeTourStep?>(null) }

    val hasLocationPermission = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    LaunchedEffect(hasCompletedHomeTour) {
        if (hasCompletedHomeTour == false && tourStep == null) {
            tourStep = HomeTourStep.AllowLocation
        }

        if (hasCompletedHomeTour == true) {
            tourStep = null
        }
    }

    LaunchedEffect(tourStep, hasLocationPermission.value) {
        if (tourStep == HomeTourStep.AllowLocation && hasLocationPermission.value) {
            tourStep = HomeTourStep.Temperature
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission.value = granted

        if (granted) {
            weatherViewModel.loadWeatherForCurrentLocation()

            if (tourStep == HomeTourStep.AllowLocation) {
                tourStep = HomeTourStep.Temperature
            }
        }
    }

    LaunchedEffect(hasLocationPermission.value) {
        if (hasLocationPermission.value) {
            weatherViewModel.loadWeatherForCurrentLocation()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(SkyDeep, SkyMid, SkyLight)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .animateContentSize(animationSpec = tween(durationMillis = 350))
        ) {
            Text(
                text = "Weather",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            WeatherCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(

                        text =
                            if (userName.isNotBlank()) {
                                if (hasCompletedHomeTour == false) {
                                    "Welcome, $userName"
                                } else {
                                    "Welcome back, $userName"
                                }
                            } else {
                                if (hasCompletedHomeTour == false) {
                                    "Welcome!"
                                } else {
                                    "Welcome back!"
                                }
                            },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Here is your weather summary for today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasLocationPermission.value) {
                Button(
                    onClick = {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(tourHighlightModifier(tourStep == HomeTourStep.AllowLocation)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanBright,
                        contentColor = SkyDeep
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Allow Location Access",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CyanBright, strokeWidth = 3.dp)
                }
            }

            if (uiState.error != null) {
                WeatherCard(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "⚠  ${uiState.error}",
                            color = ErrorRed,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Card(
                    onClick = {
                        if (hasLocationPermission.value) {
                            navController.navigate("forecast")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp)
                        .then(tourHighlightModifier(tourStep == HomeTourStep.Temperature)),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasLocationPermission.value) {
                            CardAccent
                        } else {
                            CardDark
                        }
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Temperature",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary,
                                letterSpacing = 0.8.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (hasLocationPermission.value && uiState.temperature.isNotBlank()) {
                                    "${uiState.temperature.replace(".0", "")}F"
                                } else {
                                    "--"
                                },
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasLocationPermission.value) CyanBright else TextDim
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            if (!hasLocationPermission.value) {
                                Text(
                                    text = "Allow location first",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextDim,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                WeatherCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Conditions",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary,
                                letterSpacing = 0.8.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (uiState.condition.isNotBlank()) uiState.condition else "--",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyanSoft,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                lineHeight = 24.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ActivityCardGrid(
                activitySlots = activitySlots,
                expandedActivity = expandedActivity,
                firstActivitySlot = firstActivitySlot,
                tourStep = tourStep,
                onActivityClick = { clickedSlot ->
                    expandedActivity = if (expandedActivity == clickedSlot) null else clickedSlot
                },
                uiState = uiState,
                navController = navController
            )
            // Dev information card. Commented out

//            WeatherCard(modifier = Modifier.fillMaxWidth()) {
//                Column(modifier = Modifier.padding(16.dp)) {
//                    Text(
//                        text = "Developer Info",
//                        style = MaterialTheme.typography.labelLarge,
//                        fontWeight = FontWeight.Bold,
//                        color = CyanSoft,
//                        letterSpacing = 0.8.sp
//                    )
//
//                    Spacer(modifier = Modifier.height(10.dp))
//
//                    DevInfoLine("isLoading", "${uiState.isLoading}")
//                    DevInfoLine("temperature", uiState.temperature.ifBlank { "--" })
//                    DevInfoLine("condition", uiState.condition.ifBlank { "--" })
//                    DevInfoLine("exercise", uiState.exerciseImpact.status.ifBlank { "--" })
//                    DevInfoLine("commuting", uiState.commutingImpact.status.ifBlank { "--" })
//                    DevInfoLine("dogWalking", uiState.dogWalkingImpact.status.ifBlank { "--" })
//                    DevInfoLine("expanded", expandedActivity?.label ?: "None")
//                    DevInfoLine("tourStep", tourStep?.name ?: "None")
//                    DevInfoLine("error", uiState.error ?: "None")
//                    DevInfoLine("userName", userName.ifBlank { "--" })
//                    DevInfoLine("showExercise", "$showExercise")
//                    DevInfoLine("showCommuting", "$showCommuting")
//                    DevInfoLine("showDogWalk", "$showDogWalking")
//                }
//            }

            Spacer(modifier = Modifier.height(140.dp))
        }

        if (tourStep != null && hasCompletedHomeTour == false) {
            HomeTourOverlay(
                step = tourStep!!,
                hasLocationPermission = hasLocationPermission.value,
                firstActivitySlot = firstActivitySlot,
                onNext = {
                    tourStep = nextTourStep(
                        currentStep = tourStep,
                        firstActivitySlot = firstActivitySlot
                    )
                },
                onSkip = {
                    tourStep = null
                    scope.launch {
                        appPreferences.setHomeTourCompleted()
                    }
                },
                onDone = {
                    tourStep = null
                    scope.launch {
                        appPreferences.setHomeTourCompleted()
                    }
                }
            )
        }
    }
}

@Composable
private fun ActivityCardGrid(
    activitySlots: List<ActivitySlot>,
    expandedActivity: ActivitySlot?,
    firstActivitySlot: ActivitySlot?,
    tourStep: HomeTourStep?,
    onActivityClick: (ActivitySlot) -> Unit,
    uiState: WeatherUiState,
    navController: NavHostController
) {
    var index = 0

    while (index < activitySlots.size) {
        val currentSlot = activitySlots[index]

        if (currentSlot == expandedActivity && currentSlot !is ActivitySlot.Preferences) {
            ActivityCardContent(
                slot = currentSlot,
                modifier = Modifier.fillMaxWidth(),
                isExpanded = true,
                isTourHighlighted = tourStep == HomeTourStep.FirstActivity &&
                        currentSlot == firstActivitySlot,
                uiState = uiState,
                navController = navController,
                onActivityClick = onActivityClick
            )

            Spacer(modifier = Modifier.height(14.dp))
            index++
        } else {
            val nextSlot = activitySlots.getOrNull(index + 1)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ActivityCardContent(
                    slot = currentSlot,
                    modifier = Modifier.weight(1f),
                    isExpanded = false,
                    isTourHighlighted = isTourHighlightForSlot(
                        slot = currentSlot,
                        firstActivitySlot = firstActivitySlot,
                        tourStep = tourStep
                    ),
                    uiState = uiState,
                    navController = navController,
                    onActivityClick = onActivityClick
                )

                if (nextSlot != null && nextSlot != expandedActivity) {
                    Spacer(modifier = Modifier.width(14.dp))

                    ActivityCardContent(
                        slot = nextSlot,
                        modifier = Modifier.weight(1f),
                        isExpanded = false,
                        isTourHighlighted = isTourHighlightForSlot(
                            slot = nextSlot,
                            firstActivitySlot = firstActivitySlot,
                            tourStep = tourStep
                        ),
                        uiState = uiState,
                        navController = navController,
                        onActivityClick = onActivityClick
                    )

                    index += 2
                } else {
                    Spacer(modifier = Modifier.width(14.dp))
                    Spacer(modifier = Modifier.weight(1f))
                    index++
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

private fun isTourHighlightForSlot(
    slot: ActivitySlot,
    firstActivitySlot: ActivitySlot?,
    tourStep: HomeTourStep?
): Boolean {
    return when (tourStep) {
        HomeTourStep.FirstActivity -> slot == firstActivitySlot
        HomeTourStep.Preferences -> slot is ActivitySlot.Preferences
        else -> false
    }
}

@Composable
private fun ActivityCardContent(
    slot: ActivitySlot,
    modifier: Modifier,
    isExpanded: Boolean,
    isTourHighlighted: Boolean,
    uiState: WeatherUiState,
    navController: NavHostController,
    onActivityClick: (ActivitySlot) -> Unit
) {
    when (slot) {
        ActivitySlot.Exercise -> ActivityOutcomeCard(
            modifier = modifier.then(tourHighlightModifier(isTourHighlighted)),
            title = "Outdoor Exercise",
            impact = uiState.exerciseImpact,
            isExpanded = isExpanded,
            onClick = { onActivityClick(ActivitySlot.Exercise) }
        )

        ActivitySlot.Commuting -> ActivityOutcomeCard(
            modifier = modifier.then(tourHighlightModifier(isTourHighlighted)),
            title = "Commuting",
            impact = uiState.commutingImpact,
            isExpanded = isExpanded,
            onClick = { onActivityClick(ActivitySlot.Commuting) }
        )

        ActivitySlot.DogWalking -> ActivityOutcomeCard(
            modifier = modifier.then(tourHighlightModifier(isTourHighlighted)),
            title = "Dog Walking",
            impact = uiState.dogWalkingImpact,
            isExpanded = isExpanded,
            onClick = { onActivityClick(ActivitySlot.DogWalking) }
        )

        ActivitySlot.Preferences -> {
            Card(
                onClick = { navController.navigate("preferences") },
                modifier = modifier
                    .height(150.dp)
                    .then(tourHighlightModifier(isTourHighlighted)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = CardAccent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Preferences",
                            modifier = Modifier.size(40.dp),
                            tint = CyanBright
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Preferences",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityOutcomeCard(
    modifier: Modifier,
    title: String,
    impact: ActivityImpact,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val animatedHeight by animateDpAsState(
        targetValue = if (isExpanded) 390.dp else 150.dp,
        animationSpec = tween(durationMillis = 350),
        label = "activityCardHeight"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .height(animatedHeight)
            .animateContentSize(animationSpec = tween(durationMillis = 350)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isExpanded) 22.dp else 14.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isExpanded) {
                ExpandedActivityContent(title, impact)
            } else {
                CompactActivityContent(title, impact)
            }
        }
    }
}

@Composable
private fun CompactActivityContent(
    title: String,
    impact: ActivityImpact
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = impact.status.ifBlank { "--" },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = impactStatusColor(impact.status),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = impact.message.ifBlank { "Waiting for weather data." },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tap for more info",
            style = MaterialTheme.typography.bodySmall,
            color = TextDim,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ExpandedActivityContent(
    title: String,
    impact: ActivityImpact
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = impact.status.ifBlank { "--" },
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = impactStatusColor(impact.status),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = impact.message.ifBlank { "Waiting for weather data." },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Why this outlook?",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = CyanSoft,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (impact.reasons.isEmpty()) {
            Text(
                text = "Detailed weather information is not available yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                impact.reasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            color = CyanSoft,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Tap again to collapse",
            style = MaterialTheme.typography.bodySmall,
            color = TextDim,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeTourOverlay(
    step: HomeTourStep,
    hasLocationPermission: Boolean,
    firstActivitySlot: ActivitySlot?,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onDone: () -> Unit
) {
    val title = when (step) {
        HomeTourStep.AllowLocation -> "Allow Location"
        HomeTourStep.Temperature -> "Forecast Details"
        HomeTourStep.FirstActivity -> "Activity Cards"
        HomeTourStep.Preferences -> "Preferences"
    }

    val message = when (step) {
        HomeTourStep.AllowLocation -> {
            if (hasLocationPermission) {
                "Location is allowed. The app can now load live weather for your area."
            } else {
                "Tap Allow Location Access so the app can get live weather for your current area. You must allow location to continue the tour."
            }
        }

        HomeTourStep.Temperature -> {
            "Tap the Temperature card to open the Forecast screen with hourly and weekly forecast information."
        }

        HomeTourStep.FirstActivity -> {
            if (firstActivitySlot != null) {
                "Tap an activity card to expand it. The larger card shows more detail about why the activity has a certain outcome. Tap it again to shrink it."
            } else {
                "Activity cards appear here after you select activities. They show weather-based recommendations."
            }
        }

        HomeTourStep.Preferences -> {
            "Tap Preferences to change your name or update selected activities later."
        }
    }

    val isLastStep = step == HomeTourStep.Preferences
    val canContinue = step != HomeTourStep.AllowLocation || hasLocationPermission

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = message,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onSkip,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = TextSecondary
                        )
                    ) {
                        Text("Skip")
                    }

                    Button(
                        onClick = if (isLastStep) onDone else onNext,
                        enabled = canContinue,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanBright,
                            contentColor = SkyDeep,
                            disabledContainerColor = TextDim.copy(alpha = 0.4f),
                            disabledContentColor = TextSecondary
                        )
                    ) {
                        Text(
                            text = when {
                                step == HomeTourStep.AllowLocation && !hasLocationPermission -> {
                                    "Allow Location First"
                                }

                                isLastStep -> {
                                    "Done"
                                }

                                else -> {
                                    "Next"
                                }
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun nextTourStep(
    currentStep: HomeTourStep?,
    firstActivitySlot: ActivitySlot?
): HomeTourStep? {
    return when (currentStep) {
        HomeTourStep.AllowLocation -> HomeTourStep.Temperature
        HomeTourStep.Temperature -> {
            if (firstActivitySlot != null) {
                HomeTourStep.FirstActivity
            } else {
                HomeTourStep.Preferences
            }
        }

        HomeTourStep.FirstActivity -> HomeTourStep.Preferences
        HomeTourStep.Preferences -> null
        null -> null
    }
}

private fun tourHighlightModifier(isHighlighted: Boolean): Modifier {
    return if (isHighlighted) {
        Modifier.border(
            width = 3.dp,
            color = CautionYellow,
            shape = RoundedCornerShape(20.dp)
        )
    } else {
        Modifier
    }
}

private fun impactStatusColor(status: String): Color {
    return when (status) {
        "Good" -> GoodGreen
        "Use Caution" -> CautionYellow
        "Not Ideal" -> ErrorRed
        else -> TextPrimary
    }
}

@Composable
private fun WeatherCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        content()
    }
}

@Composable
private fun DevInfoLine(
    label: String,
    value: String
) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall,
            color = TextDim
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}