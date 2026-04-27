package com.example.personalweatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.personalweatherapp.ui.theme.PersonalWeatherAppTheme
import com.example.personalweatherapp.services.AppPreferences
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PersonalWeatherAppTheme {
                val context = LocalContext.current
                val appPreferences = remember {
                    AppPreferences(context)
                }

                /*
                    Reads whether the user already completed
                    the Welcome screen.

                    collectAsState converts Flow<Boolean> into Compose state.
                    The UI automatically updates if the value changes.
                 */
                val hasCompletedWelcome by
                appPreferences.hasCompletedWelcome.collectAsState(
                    initial = false
                )

                /*
                    This determines which screen will open first,
                    If welcome screen has almready been competed,
                    user goes to home screen, otherwise they start
                    on the welcome screen
                */
                val startDestination =
                    if (hasCompletedWelcome) {
                        "home"
                    } else {
                        "welcome"
                    }

                // Handles moving between screens
                val navController = rememberNavController()
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // Welcome screen, only shows on first startup
                        composable("welcome") {
                            WelcomeScreen(
                                navController,
                                appPreferences
                            )
                        }
                        // Home screen
                        composable("home") {
                            HomeScreen(
                                navController,
                                appPreferences
                            )
                        }
                        // Preferences screen
                        composable("preferences") {
                            PreferencesScreen(
                                navController,
                                appPreferences
                            )
                        }
                        // Forecast screen
                        composable("forecast") {
                            ForecastScreen(navController)
                        }
                    }
                }
            }
        }
    }
}