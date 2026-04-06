package com.example.weatherapp.utils

import android.annotation.SuppressLint
import android.location.Location
import android.util.Log
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class LocationUtils @Inject constructor(
    private val fusedLocationClient: FusedLocationProviderClient
) {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        Log.d("LocationUtils", "getCurrentLocation")
        return suspendCancellableCoroutine { cont ->
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    Log.d("LocationUtils", "$location")
                    cont.resume(location)
                } else {
                    fusedLocationClient.getCurrentLocation(
                        CurrentLocationRequest.Builder()
                            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                            .build(),
                        null
                    ).addOnSuccessListener { currentLocation ->
                        Log.d("LocationUtils", "$currentLocation")
                        cont.resume(currentLocation)
                    }.addOnFailureListener {
                        cont.resume(null)
                    }
                }
            }.addOnFailureListener {
                cont.resume(null)
            }
        }
    }
}
