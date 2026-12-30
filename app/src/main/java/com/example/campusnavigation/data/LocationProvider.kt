package com.example.campusnavigation.data

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

/** Where the phone is now, or null if it can't tell. Ask for location permission first. */
@SuppressLint("MissingPermission")
suspend fun currentPosition(context: Context): Position? = runCatching {
    LocationServices.getFusedLocationProviderClient(context)
        .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .await()
        ?.let { Position(it.latitude, it.longitude) }
}.getOrNull()
