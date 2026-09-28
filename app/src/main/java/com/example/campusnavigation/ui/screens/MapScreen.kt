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
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.MarkerState
@Composable
fun MapScreen(
    vm: MainViewModel,
    modifier: Modifier = Modifier,
    onOpenDetails: (String) -> Unit
) {
    val spots = listOf(
        StudySpot(
            id = "1",
            name = "Group Study Rooms",
            noiseLevel = "Moderate",
            latitude = 55.0051796,
            longitude = -7.3237423,
            openingHours = "8am – 10pm"
        ),
        StudySpot(
            id = "2",
            name = "Quiet Library",
            noiseLevel = "Quiet",
            latitude = 55.0056440,
            longitude = -7.3241429,
            openingHours = "6am – 10pm"
        ),
        StudySpot(
            id = "3",
            name = "Classroom",
            noiseLevel = "Quiet",
            latitude = 55.0068810,
            longitude = -7.3237422,
            openingHours = "3pm – 8pm"
        ),
        StudySpot(
            id = "4",
            name = "Student Union",
            noiseLevel = "Loud",
            latitude = 55.0061954,
            longitude = -7.3227072,
            openingHours = "9am – 6pm"
        ),
        StudySpot(
            id = "5",
            name = "Timberquay",
            noiseLevel = "Quiet",
            latitude = 55.0058647,
            longitude = -7.3203381,
            openingHours = "9am – 6pm"
        )
    )

    val context = LocalContext.current

    // Default camera near (example) Belfast campus; adjust to your campus
    val start = LatLng(54.5843, -5.9360)
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(55.0064589, -7.3231314), // Ulster University
            15f
        )
    }

    var selected by remember { mutableStateOf<StudySpot?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(0.dp)) {
        Text("Map", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraState
        ) {
            spots.forEach { spot ->
                val pos = LatLng(spot.latitude, spot.longitude)
                Marker(
                    state = MarkerState(position = pos),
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

    if (selected != null) {
        val spot = selected!!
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
