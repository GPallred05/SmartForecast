package com.example.personalweatherapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.personalweatherapp.services.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val SkyDeep = Color(0xFF0A1929)
private val SkyMid = Color(0xFF0D3B6E)
private val SkyLight = Color(0xFF1565C0)

private val CardDark = Color(0xFF112240)
private val CyanBright = Color(0xFF00E5FF)

private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFFB0C4DE)
private val ErrorRed = Color(0xFFFF5252)

@Composable
fun PreferencesScreen(
    navController: NavHostController,
    appPreferences: AppPreferences
) {
    val savedName by appPreferences.userName.collectAsState(initial = null)

    val savedExercise by appPreferences.activityExercise.collectAsState(initial = null)
    val savedCommuting by appPreferences.activityCommuting.collectAsState(initial = null)
    val savedDogWalking by appPreferences.activityDogWalking.collectAsState(initial = null)

    val savedExerciseMinTemp by appPreferences.exerciseMinTemp.collectAsState(initial = null)
    val savedExerciseMaxTemp by appPreferences.exerciseMaxTemp.collectAsState(initial = null)
    val savedExerciseMaxWind by appPreferences.exerciseMaxWind.collectAsState(initial = null)

    val savedCommutingMaxWind by appPreferences.commutingMaxWind.collectAsState(initial = null)

    val savedDogWalkMinSafeTemp by appPreferences.dogWalkMinSafeTemp.collectAsState(initial = null)
    val savedDogWalkMaxSafeTemp by appPreferences.dogWalkMaxSafeTemp.collectAsState(initial = null)
    val savedDogWalkCautionMinTemp by appPreferences.dogWalkCautionMinTemp.collectAsState(initial = null)
    val savedDogWalkCautionMaxTemp by appPreferences.dogWalkCautionMaxTemp.collectAsState(initial = null)
    val savedDogWalkMaxWind by appPreferences.dogWalkMaxWind.collectAsState(initial = null)

    var name by remember { mutableStateOf("") }

    var exerciseChecked by remember { mutableStateOf(false) }
    var commutingChecked by remember { mutableStateOf(false) }
    var dogWalkingChecked by remember { mutableStateOf(false) }

    var exerciseMinTemp by remember { mutableFloatStateOf(35f) }
    var exerciseMaxTemp by remember { mutableFloatStateOf(92f) }
    var exerciseMaxWind by remember { mutableFloatStateOf(18f) }

    var commutingMaxWind by remember { mutableFloatStateOf(25f) }

    var dogWalkMinSafeTemp by remember { mutableFloatStateOf(25f) }
    var dogWalkMaxSafeTemp by remember { mutableFloatStateOf(90f) }
    var dogWalkCautionMinTemp by remember { mutableFloatStateOf(40f) }
    var dogWalkCautionMaxTemp by remember { mutableFloatStateOf(82f) }
    var dogWalkMaxWind by remember { mutableFloatStateOf(16f) }

    var initialised by remember { mutableStateOf(false) }

    LaunchedEffect(
        savedName,
        savedExercise,
        savedCommuting,
        savedDogWalking,
        savedExerciseMinTemp,
        savedExerciseMaxTemp,
        savedExerciseMaxWind,
        savedCommutingMaxWind,
        savedDogWalkMinSafeTemp,
        savedDogWalkMaxSafeTemp,
        savedDogWalkCautionMinTemp,
        savedDogWalkCautionMaxTemp,
        savedDogWalkMaxWind
    ) {
        if (
            !initialised &&
            savedName != null &&
            savedExercise != null &&
            savedCommuting != null &&
            savedDogWalking != null &&
            savedExerciseMinTemp != null &&
            savedExerciseMaxTemp != null &&
            savedExerciseMaxWind != null &&
            savedCommutingMaxWind != null &&
            savedDogWalkMinSafeTemp != null &&
            savedDogWalkMaxSafeTemp != null &&
            savedDogWalkCautionMinTemp != null &&
            savedDogWalkCautionMaxTemp != null &&
            savedDogWalkMaxWind != null
        ) {
            name = savedName!!

            exerciseChecked = savedExercise!!
            commutingChecked = savedCommuting!!
            dogWalkingChecked = savedDogWalking!!

            exerciseMinTemp = savedExerciseMinTemp!!.toFloat()
            exerciseMaxTemp = savedExerciseMaxTemp!!.toFloat()
            exerciseMaxWind = savedExerciseMaxWind!!.toFloat()

            commutingMaxWind = savedCommutingMaxWind!!.toFloat()

            dogWalkMinSafeTemp = savedDogWalkMinSafeTemp!!.toFloat()
            dogWalkMaxSafeTemp = savedDogWalkMaxSafeTemp!!.toFloat()
            dogWalkCautionMinTemp = savedDogWalkCautionMinTemp!!.toFloat()
            dogWalkCautionMaxTemp = savedDogWalkCautionMaxTemp!!.toFloat()
            dogWalkMaxWind = savedDogWalkMaxWind!!.toFloat()

            initialised = true
        }
    }

    val exerciseValuesValid =
        !exerciseChecked || exerciseMinTemp < exerciseMaxTemp

    val dogWalkingValuesValid =
        !dogWalkingChecked ||
                dogWalkMinSafeTemp < dogWalkCautionMinTemp &&
                dogWalkCautionMinTemp < dogWalkCautionMaxTemp &&
                dogWalkCautionMaxTemp < dogWalkMaxSafeTemp

    val canSave = exerciseValuesValid && dogWalkingValuesValid

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Preferences",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Update your name, selected activities, and activity rules",
                fontSize = 15.sp,
                color = TextSecondary,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 48.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    ActivityCheckbox(
                        label = "Outdoor Exercise",
                        checked = exerciseChecked,
                        onCheckedChange = {
                            exerciseChecked = it
                        }
                    )

                    AnimatedVisibility(visible = exerciseChecked) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))

                            SliderSetting(
                                title = "Too Cold for Exercise",
                                description = "Exercise will show caution below this temperature.",
                                value = exerciseMinTemp,
                                valueLabel = "${exerciseMinTemp.roundToInt()}°F",
                                range = -20f..120f,
                                steps = 139,
                                onValueChange = {
                                    exerciseMinTemp = it
                                }
                            )

                            SliderSetting(
                                title = "Too Hot for Exercise",
                                description = "Exercise will show caution above this temperature.",
                                value = exerciseMaxTemp,
                                valueLabel = "${exerciseMaxTemp.roundToInt()}°F",
                                range = -20f..120f,
                                steps = 139,
                                onValueChange = {
                                    exerciseMaxTemp = it
                                }
                            )

                            SliderSetting(
                                title = "Exercise Wind Sensitivity",
                                description = "Exercise will show caution at or above this wind speed.",
                                value = exerciseMaxWind,
                                valueLabel = "${exerciseMaxWind.roundToInt()} mph",
                                range = 0f..80f,
                                steps = 79,
                                onValueChange = {
                                    exerciseMaxWind = it
                                }
                            )

                            OutlinedButton(
                                onClick = {
                                    exerciseMinTemp = 35f
                                    exerciseMaxTemp = 92f
                                    exerciseMaxWind = 18f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = CyanBright
                                )
                            ) {
                                Text("Reset Exercise Defaults")
                            }

                            if (!exerciseValuesValid) {
                                ErrorText("The cold temperature must be lower than the hot temperature.")
                            }

                            SectionDivider()
                        }
                    }

                    ActivityCheckbox(
                        label = "Commuting",
                        checked = commutingChecked,
                        onCheckedChange = {
                            commutingChecked = it
                        }
                    )

                    AnimatedVisibility(visible = commutingChecked) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))

                            SliderSetting(
                                title = "Commuting Wind Sensitivity",
                                description = "Commuting will show caution at or above this wind speed.",
                                value = commutingMaxWind,
                                valueLabel = "${commutingMaxWind.roundToInt()} mph",
                                range = 0f..80f,
                                steps = 79,
                                onValueChange = {
                                    commutingMaxWind = it
                                }
                            )

                            OutlinedButton(
                                onClick = {
                                    commutingMaxWind = 25f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = CyanBright
                                )
                            ) {
                                Text("Reset Commuting Defaults")
                            }

                            SectionDivider()
                        }
                    }

                    ActivityCheckbox(
                        label = "Dog Walking",
                        checked = dogWalkingChecked,
                        onCheckedChange = {
                            dogWalkingChecked = it
                        }
                    )

                    AnimatedVisibility(visible = dogWalkingChecked) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))

                            SliderSetting(
                                title = "Unsafe Cold for Dog Walking",
                                description = "Dog walking will be Not Ideal below this temperature.",
                                value = dogWalkMinSafeTemp,
                                valueLabel = "${dogWalkMinSafeTemp.roundToInt()}°F",
                                range = -20f..120f,
                                steps = 139,
                                onValueChange = {
                                    dogWalkMinSafeTemp = it
                                }
                            )

                            SliderSetting(
                                title = "Caution Cold for Dog Walking",
                                description = "Dog walking will show caution below this temperature.",
                                value = dogWalkCautionMinTemp,
                                valueLabel = "${dogWalkCautionMinTemp.roundToInt()}°F",
                                range = -20f..120f,
                                steps = 139,
                                onValueChange = {
                                    dogWalkCautionMinTemp = it
                                }
                            )

                            SliderSetting(
                                title = "Caution Heat for Dog Walking",
                                description = "Dog walking will show caution above this temperature.",
                                value = dogWalkCautionMaxTemp,
                                valueLabel = "${dogWalkCautionMaxTemp.roundToInt()}°F",
                                range = -20f..120f,
                                steps = 139,
                                onValueChange = {
                                    dogWalkCautionMaxTemp = it
                                }
                            )

                            SliderSetting(
                                title = "Unsafe Heat for Dog Walking",
                                description = "Dog walking will be Not Ideal above this temperature.",
                                value = dogWalkMaxSafeTemp,
                                valueLabel = "${dogWalkMaxSafeTemp.roundToInt()}°F",
                                range = -20f..120f,
                                steps = 139,
                                onValueChange = {
                                    dogWalkMaxSafeTemp = it
                                }
                            )

                            SliderSetting(
                                title = "Dog Walking Wind Sensitivity",
                                description = "Dog walking will show caution at or above this wind speed.",
                                value = dogWalkMaxWind,
                                valueLabel = "${dogWalkMaxWind.roundToInt()} mph",
                                range = 0f..80f,
                                steps = 79,
                                onValueChange = {
                                    dogWalkMaxWind = it
                                }
                            )

                            OutlinedButton(
                                onClick = {
                                    dogWalkMinSafeTemp = 25f
                                    dogWalkMaxSafeTemp = 90f
                                    dogWalkCautionMinTemp = 40f
                                    dogWalkCautionMaxTemp = 82f
                                    dogWalkMaxWind = 16f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = CyanBright
                                )
                            ) {
                                Text("Reset Dog Walking Defaults")
                            }

                            if (!dogWalkingValuesValid) {
                                ErrorText(
                                    "Dog walking temperatures must stay in this order: unsafe cold, caution cold, caution heat, unsafe heat."
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Your Name",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    if (it.length <= 10) {
                        name = it
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Enter your name",
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = CyanBright,
                    focusedBorderColor = CyanBright,
                    unfocusedBorderColor = TextSecondary.copy(alpha = 0.4f),
                    focusedContainerColor = CardDark,
                    unfocusedContainerColor = CardDark
                )
            )

            Text(
                text = "${name.length}/10",
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (!canSave) {
                ErrorText("Fix the activity condition values before saving.")
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    CoroutineScope(Dispatchers.Main).launch {
                        appPreferences.saveUserPreferences(
                            name = name.trim(),
                            exercise = exerciseChecked,
                            commuting = commutingChecked,
                            dogWalking = dogWalkingChecked
                        )

                        appPreferences.saveActivityThresholds(
                            exerciseMinTemp = exerciseMinTemp.roundToInt().toDouble(),
                            exerciseMaxTemp = exerciseMaxTemp.roundToInt().toDouble(),
                            exerciseMaxWind = exerciseMaxWind.roundToInt().toDouble(),
                            commutingMaxWind = commutingMaxWind.roundToInt().toDouble(),
                            dogWalkMinSafeTemp = dogWalkMinSafeTemp.roundToInt().toDouble(),
                            dogWalkMaxSafeTemp = dogWalkMaxSafeTemp.roundToInt().toDouble(),
                            dogWalkCautionMinTemp = dogWalkCautionMinTemp.roundToInt().toDouble(),
                            dogWalkCautionMaxTemp = dogWalkCautionMaxTemp.roundToInt().toDouble(),
                            dogWalkMaxWind = dogWalkMaxWind.roundToInt().toDouble()
                        )

                        navController.popBackStack()
                    }
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanBright,
                    contentColor = SkyDeep,
                    disabledContainerColor = TextSecondary.copy(alpha = 0.25f),
                    disabledContentColor = TextSecondary
                )
            ) {
                Text(
                    text = "Save Preferences",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SliderSetting(
    title: String,
    description: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = valueLabel,
                color = CyanBright,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = CyanBright,
                activeTrackColor = CyanBright,
                inactiveTrackColor = TextSecondary.copy(alpha = 0.35f)
            )
        )
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 14.dp),
        color = TextSecondary.copy(alpha = 0.25f)
    )
}

@Composable
private fun ErrorText(
    message: String
) {
    Text(
        text = message,
        color = ErrorRed,
        fontSize = 13.sp,
        modifier = Modifier.fillMaxWidth()
    )
}