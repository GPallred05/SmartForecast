package com.example.personalweatherapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
private val SkyDeep = Color(0xFF0A1929)
private val SkyMid = Color(0xFF0D3B6E)
private val SkyLight = Color(0xFF1565C0)

private val CardDark = Color(0xFF112240)
private val CyanBright = Color(0xFF00E5FF)

private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFFB0C4DE)

/*
    WelcomeScreen is only shown the first time the app is opened.

    After completion, the app stores a flag so the
    Welcome screen does not appear again.
 */
@Composable
fun WelcomeScreen(
    navController: NavHostController,
    appPreferences: AppPreferences
) {

    /*
        Local UI state for selected activities.

        remember + mutableStateOf allows Compose to
        automatically update the UI when changed.
     */
    var exerciseChecked by remember { mutableStateOf(false) }
    var commutingChecked by remember { mutableStateOf(false) }
    var dogWalkingChecked by remember { mutableStateOf(false) }

    //Stores the name input
    var name by remember { mutableStateOf("") }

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

            Spacer(modifier = Modifier.height(40.dp))

            // Main Title text
            Text(
                text = "Welcome",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Please select your activities",
                fontSize = 16.sp,
                color = TextSecondary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text =
                    "These activities will appear on your home screen with weather-based recommendations. You can update your name, selected activities, and their thresholds from the Preferences screen later.",
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 20.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Section with selectable activity checkboxes
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardDark
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    // Outdoor Exercise
                    ActivityCheckbox(
                        label = "Outdoor Exercise",
                        checked = exerciseChecked,
                        onCheckedChange = {
                            exerciseChecked = it
                        }
                    )

                    // Commuting
                    ActivityCheckbox(
                        label = "Commuting",
                        checked = commutingChecked,
                        onCheckedChange = {
                            commutingChecked = it
                        }
                    )

                    // Dog Walking
                    ActivityCheckbox(
                        label = "Dog Walking",
                        checked = dogWalkingChecked,
                        onCheckedChange = {
                            dogWalkingChecked = it
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Label above name textbox
            Text(
                text = "Your Name",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            // Textbox input for name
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

            // Character counter for name textbox
            Text(
                text = "${name.length}/10",
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Continue button
            Button(
                onClick = {

                    CoroutineScope(Dispatchers.Main).launch {

                        // Save the selected activities and name
                        appPreferences.saveUserPreferences(
                            name = name.trim(),
                            exercise = exerciseChecked,
                            commuting = commutingChecked,
                            dogWalking = dogWalkingChecked
                        )

                        // Mark the welcome screen as completed so it does not get shown again
                        appPreferences.setWelcomeCompleted()

                        // Take user to home screen and remove home screen from stack
                        navController.navigate("home") {
                            popUpTo("welcome") {
                                inclusive = true
                            }
                        }
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(14.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanBright,
                    contentColor = SkyDeep
                )
            ) {

                Text(
                    text = "Continue",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// Checkbox rows for activities
@Composable
fun ActivityCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,

            onCheckedChange = onCheckedChange,

            colors = CheckboxDefaults.colors(
                checkedColor = CyanBright,
                uncheckedColor = TextSecondary,
                checkmarkColor = SkyDeep
            )
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Activity name label
        Text(
            text = label,
            fontSize = 16.sp,
            color = TextPrimary
        )
    }
}