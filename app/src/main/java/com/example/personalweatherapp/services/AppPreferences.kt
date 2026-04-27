package com.example.personalweatherapp.services

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.doublePreferencesKey

/*
    Creates a DataStore instance attached to Context

    DataStore is used instead of SharedPreferences because it is
    asynchronus, safer, and Google told me to

    The stored file will be named: app_preferences.preferences_pb
 */
val Context.dataStore by preferencesDataStore(name = "app_preferences")

/*
    AppPreferences is a helper class used to read and write
    small saved user settings for the app.

    Saved data includes:
    - chosen activities
    - chosen name
    - Whether welcome screen and home screen tour have been completed
 */
class AppPreferences(private val context: Context) {

    companion object {

        // Boolean to track if user has completed welcome screen yet
        val HAS_COMPLETED_WELCOME =
            booleanPreferencesKey("has_completed_welcome")

        // Boolena to track if user has completed the home tour
        val HAS_COMPLETED_HOME_TOUR =
            booleanPreferencesKey("has_completed_home_tour")

        // Stores users chosen name
        val USER_NAME =
            stringPreferencesKey("user_name")

        // Boolean to store if outdoor exercise activity is selected
        val ACTIVITY_EXERCISE =
            booleanPreferencesKey("activity_exercise")

        // Boolean to store if commuting activity is selected
        val ACTIVITY_COMMUTING =
            booleanPreferencesKey("activity_commuting")

        // Boolean to store if dog walking activity is selected
        val ACTIVITY_DOG_WALKING =
            booleanPreferencesKey("activity_dog_walking")

        // Values to store user defines thresholds
        val EXERCISE_MIN_TEMP = doublePreferencesKey("exercise_min_temp")
        val EXERCISE_MAX_TEMP = doublePreferencesKey("exercise_max_temp")
        val EXERCISE_MAX_WIND = doublePreferencesKey("exercise_max_wind")

        val COMMUTING_MAX_WIND = doublePreferencesKey("commuting_max_wind")

        val DOG_WALK_MIN_SAFE_TEMP = doublePreferencesKey("dog_walk_min_safe_temp")
        val DOG_WALK_MAX_SAFE_TEMP = doublePreferencesKey("dog_walk_max_safe_temp")
        val DOG_WALK_CAUTION_MIN_TEMP = doublePreferencesKey("dog_walk_caution_min_temp")
        val DOG_WALK_CAUTION_MAX_TEMP = doublePreferencesKey("dog_walk_caution_max_temp")
        val DOG_WALK_MAX_WIND = doublePreferencesKey("dog_walk_max_wind")
    }

    /*
        2 Flow<Boolean>'s that emit the saved states for welcome completion
        and home tour completion. If no value exists, default is false
    */
    val hasCompletedWelcome: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[HAS_COMPLETED_WELCOME] ?: false
        }

    val hasCompletedHomeTour: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[HAS_COMPLETED_HOME_TOUR] ?: false
        }

    //Flow<String> that emits the saved name. Deafult is blank
    val userName: Flow<String> =
        context.dataStore.data.map { prefs ->
            prefs[USER_NAME] ?: ""
        }

    /*
        3 Flow<Boolean>'s that emit whether each of the outdoor activities
        are selected. Default is false
    */
    val activityExercise: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[ACTIVITY_EXERCISE] ?: false
        }

    val activityCommuting: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[ACTIVITY_COMMUTING] ?: false
        }

    val activityDogWalking: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[ACTIVITY_DOG_WALKING] ?: false
        }

    // Marks the welcome screen as completed
    // Called after the user pressed continue on first launch
    suspend fun setWelcomeCompleted() {
        context.dataStore.edit { prefs ->
            prefs[HAS_COMPLETED_WELCOME] = true
        }
    }

    // Marks the home screen tour as completed
    // Called after the user finished or skips the tour
    suspend fun setHomeTourCompleted() {
        context.dataStore.edit { prefs ->
            prefs[HAS_COMPLETED_HOME_TOUR] = true
        }
    }

    // More flows for user defined thresholds
    val exerciseMinTemp: Flow<Double> =
        context.dataStore.data.map { it[EXERCISE_MIN_TEMP] ?: 35.0 }

    val exerciseMaxTemp: Flow<Double> =
        context.dataStore.data.map { it[EXERCISE_MAX_TEMP] ?: 92.0 }

    val exerciseMaxWind: Flow<Double> =
        context.dataStore.data.map { it[EXERCISE_MAX_WIND] ?: 18.0 }

    val commutingMaxWind: Flow<Double> =
        context.dataStore.data.map { it[COMMUTING_MAX_WIND] ?: 25.0 }

    val dogWalkMinSafeTemp: Flow<Double> =
        context.dataStore.data.map { it[DOG_WALK_MIN_SAFE_TEMP] ?: 25.0 }

    val dogWalkMaxSafeTemp: Flow<Double> =
        context.dataStore.data.map { it[DOG_WALK_MAX_SAFE_TEMP] ?: 90.0 }

    val dogWalkCautionMinTemp: Flow<Double> =
        context.dataStore.data.map { it[DOG_WALK_CAUTION_MIN_TEMP] ?: 40.0 }

    val dogWalkCautionMaxTemp: Flow<Double> =
        context.dataStore.data.map { it[DOG_WALK_CAUTION_MAX_TEMP] ?: 82.0 }

    val dogWalkMaxWind: Flow<Double> =
        context.dataStore.data.map { it[DOG_WALK_MAX_WIND] ?: 16.0 }

    // Saves the user defined activity thresholds
    suspend fun saveActivityThresholds(
        exerciseMinTemp: Double,
        exerciseMaxTemp: Double,
        exerciseMaxWind: Double,
        commutingMaxWind: Double,
        dogWalkMinSafeTemp: Double,
        dogWalkMaxSafeTemp: Double,
        dogWalkCautionMinTemp: Double,
        dogWalkCautionMaxTemp: Double,
        dogWalkMaxWind: Double
    ) {
        context.dataStore.edit { prefs ->
            prefs[EXERCISE_MIN_TEMP] = exerciseMinTemp
            prefs[EXERCISE_MAX_TEMP] = exerciseMaxTemp
            prefs[EXERCISE_MAX_WIND] = exerciseMaxWind

            prefs[COMMUTING_MAX_WIND] = commutingMaxWind

            prefs[DOG_WALK_MIN_SAFE_TEMP] = dogWalkMinSafeTemp
            prefs[DOG_WALK_MAX_SAFE_TEMP] = dogWalkMaxSafeTemp
            prefs[DOG_WALK_CAUTION_MIN_TEMP] = dogWalkCautionMinTemp
            prefs[DOG_WALK_CAUTION_MAX_TEMP] = dogWalkCautionMaxTemp
            prefs[DOG_WALK_MAX_WIND] = dogWalkMaxWind
        }
    }

    // Saves all editable user preferences at once
    // This is used by: WelcomeScreen and PreferencesScreen
    suspend fun saveUserPreferences(
        name: String,
        exercise: Boolean,
        commuting: Boolean,
        dogWalking: Boolean
    ) {
        context.dataStore.edit { prefs ->

            // Save name
            prefs[USER_NAME] = name

            // Save activity selections
            prefs[ACTIVITY_EXERCISE] = exercise
            prefs[ACTIVITY_COMMUTING] = commuting
            prefs[ACTIVITY_DOG_WALKING] = dogWalking
        }
    }
}