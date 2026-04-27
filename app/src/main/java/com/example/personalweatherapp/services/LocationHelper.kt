package com.example.personalweatherapp.services

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

/*
    LocationHelper handles retrieving the user's current device location

    It uses Google's Fused Location Provider, to get a location from
    things like GPS, WiFi, and your network
 */
class LocationHelper(private val context: Context) {

    /*
        FusedLocationProviderClient is the Google Play Services client used
        to request location data
     */
    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    /*
        Gets the current high accuracy location

        Asks device for current location

        Suppress missing permissions because permission checking is handled before
        this function gets called. without permission, this function will not be called
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        return fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .await()
    }
}