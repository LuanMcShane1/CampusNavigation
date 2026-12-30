package com.example.campusnavigation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campusnavigation.ui.MainViewModel

@Composable
fun SpotDetailsScreen(
    vm: MainViewModel,
    spotId: String,
    onBack: () -> Unit
) {
    val spots by vm.spots.collectAsState()
    val allReviews by vm.reviews.collectAsState()
    val error by vm.error.collectAsState()
    val favorites by vm.favorites.collectAsState()

    var comment by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }

    val spot = spots.find { it.id == spotId } ?: return
    val reviews = allReviews[spotId].orEmpty()

    Column(modifier = Modifier.safeDrawingPadding().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("← Back") }
            TextButton(onClick = { vm.toggleFavorite(spotId) }) {
                Text(if (favorites.contains(spotId)) "★ Favourite" else "☆ Favourite")
            }
        }

        Text(spot.name, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text("Noise: ${spot.noiseLevel}")
        Text("Capacity: ${spot.capacity}")
        Text("Hours: ${spot.openingHours}")
        Text("Rating: ${spot.ratingText}")
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Spacer(Modifier.height(16.dp))
        Text("Rate this spot", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        RatingRow(rating = rating, onRating = { rating = it })

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it.take(500) },
            label = { Text("Write a review") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                vm.submitReview(spotId, comment.trim(), rating)
                comment = ""
            },
            enabled = comment.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Submit") }

        Spacer(Modifier.height(18.dp))
        Text(if (reviews.isEmpty()) "No reviews yet" else "Reviews", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(reviews) { r ->
                Card(elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Rating: ${r.rating}/5", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(r.comment, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingRow(rating: Int, onRating: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in 1..5) {
            TextButton(onClick = { onRating(i) }) {
                Text(if (i <= rating) "★" else "☆")
            }
        }
    }
}
