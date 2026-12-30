package com.example.campusnavigation.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.campusnavigation.data.StudySpot
import com.example.campusnavigation.ui.MainViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun MapScreen(
    vm: MainViewModel,
    modifier: Modifier = Modifier,
    onOpenDetails: (String) -> Unit
) {
    val spots by vm.spots.collectAsState()
    val context = LocalContext.current

    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(55.0064589, -7.3231314), // Magee campus
            15f
        )
    }

    var selected by remember { mutableStateOf<StudySpot?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Text("Map", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraState
        ) {
            spots.forEach { spot ->
                val pos = LatLng(spot.latitude, spot.longitude)
                Marker(
                    state = remember(spot.id) { MarkerState(position = pos) },
                    title = spot.name,
                    snippet = "Noise: ${spot.noiseLevel}",
                    onClick = {
                        selected = spot
                        true
                    }
                )
            }
        }
    }

    selected?.let { spot ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(spot.name) },
            text = { Text("Noise: ${spot.noiseLevel}\nOpen: ${spot.openingHours}") },
            confirmButton = {
                Button(onClick = {
                    selected = null
                    onOpenDetails(spot.id)
                }) { Text("Details") }
            },
            dismissButton = {
                TextButton(onClick = {
                    val uri = Uri.parse("google.navigation:q=${spot.latitude},${spot.longitude}")
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        setPackage("com.google.android.apps.maps")
                    }
                    runCatching { context.startActivity(intent) }
                    selected = null
                }) { Text("Navigate") }
            }
        )
    }
}
