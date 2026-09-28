package com.example.campusnavigation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.example.campusnavigation.data.StudySpot
import com.example.campusnavigation.ui.MainViewModel

@Composable
fun HomeScreen(
    vm: MainViewModel,
    modifier: Modifier = Modifier,
    onOpenDetails: (String) -> Unit
) {
    val spots by vm.spots.collectAsState()
    val favorites by vm.favorites.collectAsState()

    var noiseFilter by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Distance") }
    var showFavOnly by remember { mutableStateOf(false) }

    // ⭐ Recommended logic
    val recommendedSpots = spots
        .filter { it.noiseLevel.equals("Quiet", true) }
        .sortedByDescending { it.ratingAvg }
        .take(2)

    Column(modifier = modifier.padding(16.dp)) {
        Text("Study spots", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(10.dp))

        ControlsRow(
            noiseFilter = noiseFilter,
            onNoiseFilter = { value -> noiseFilter = value },
            sortBy = sortBy,
            onSortBy = { value -> sortBy = value },
            showFavOnly = showFavOnly,
            onToggleFavOnly = { showFavOnly = !showFavOnly }
        )

        Spacer(Modifier.height(10.dp))

        val filtered = spots
            .filter { noiseFilter == "All" || it.noiseLevel.equals(noiseFilter, true) }
            .filter { !showFavOnly || favorites.contains(it.id) }

        val sorted = when (sortBy) {
            "Rating" -> filtered.sortedByDescending { it.ratingAvg }
            else -> filtered
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {

            // ⭐ Recommended section
            if (recommendedSpots.isNotEmpty()) {
                item {
                    Text(
                        text = "Recommended for You",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                items(
                    items = recommendedSpots,
                    key = { spot -> "recommended_${spot.id}" } // ✅ unique keys
                ) { spot ->
                    RecommendedSpotCard(
                        spot = spot,
                        onClick = { onOpenDetails(spot.id) }
                    )
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "All Study Spots",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            // 📋 All spots list
            items(
                items = sorted,
                key = { spot -> "all_${spot.id}" } // ✅ unique keys
            ) { spot ->
                SpotCard(
                    spot = spot,
                    isFavorite = favorites.contains(spot.id),
                    onToggleFavorite = { vm.toggleFavorite(spot.id) },
                    onClick = { onOpenDetails(spot.id) }
                )
            }
        }
    }
}

@Composable
private fun ControlsRow(
    noiseFilter: String,
    onNoiseFilter: (String) -> Unit,
    sortBy: String,
    onSortBy: (String) -> Unit,
    showFavOnly: Boolean,
    onToggleFavOnly: () -> Unit
) {
    var noiseExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            TextButton(onClick = { noiseExpanded = true }) {
                Text("Noise: $noiseFilter")
            }
            DropdownMenu(
                expanded = noiseExpanded,
                onDismissRequest = { noiseExpanded = false }
            ) {
                listOf("All", "Quiet", "Moderate", "Loud").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onNoiseFilter(option)
                            noiseExpanded = false
                        }
                    )
                }
            }
        }

        Column {
            TextButton(onClick = { sortExpanded = true }) {
                Text("Sort: $sortBy")
            }
            DropdownMenu(
                expanded = sortExpanded,
                onDismissRequest = { sortExpanded = false }
            ) {
                listOf("Distance", "Rating").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSortBy(option)
                            sortExpanded = false
                        }
                    )
                }
            }
        }

        TextButton(onClick = onToggleFavOnly) {
            Text(if (showFavOnly) "★ Fav" else "☆ All")
        }
    }
}

@Composable
private fun SpotCard(
    spot: StudySpot,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(spot.name, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Noise: ${spot.noiseLevel} • Capacity: ${spot.capacity}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Rating: ${"%.1f".format(spot.ratingAvg)} (${spot.ratingCount})",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                IconButton(onClick = onToggleFavorite) {
                    Text(
                        text = if (isFavorite) "★" else "☆",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendedSpotCard(
    spot: StudySpot,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(spot.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Quiet • Capacity ${spot.capacity}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "⭐ Recommended",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
