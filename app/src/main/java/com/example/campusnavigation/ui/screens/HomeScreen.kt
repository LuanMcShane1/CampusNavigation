package com.example.campusnavigation.ui.screens

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.campusnavigation.data.SpotSort
import com.example.campusnavigation.data.StudySpot
import com.example.campusnavigation.data.currentPosition
import com.example.campusnavigation.data.distanceFrom
import com.example.campusnavigation.data.filterAndSort
import com.example.campusnavigation.data.formatDistance
import com.example.campusnavigation.data.recommended
import com.example.campusnavigation.ui.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    vm: MainViewModel,
    modifier: Modifier = Modifier,
    onOpenDetails: (String) -> Unit
) {
    val spots by vm.spots.collectAsState()
    val favorites by vm.favorites.collectAsState()

    val position by vm.position.collectAsState()
    val error by vm.error.collectAsState()

    var noise by remember { mutableStateOf<String?>(null) }
    var sort by remember { mutableStateOf(SpotSort.Name) }
    var favoritesOnly by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val askForLocation = rememberLauncherForActivityResult(RequestMultiplePermissions()) { granted ->
        // People can choose to share only a rough location, which is good enough here
        if (granted.values.any { it }) scope.launch { vm.setPosition(currentPosition(context)) }
        else vm.setPosition(null)
    }

    val recommended = remember(spots) { spots.recommended() }
    val visible = remember(spots, favorites, noise, sort, favoritesOnly, position) {
        spots.filterAndSort(noise, if (favoritesOnly) favorites else null, sort, position)
    }

    Column(modifier = modifier.padding(16.dp)) {
        Text("Study spots", style = MaterialTheme.typography.headlineMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Picker("Noise: ${noise ?: "All"}", listOf(null, "Quiet", "Moderate", "Loud"), { it ?: "All" }) { noise = it }
            Picker("Sort: ${sort.label}", SpotSort.entries, { it.label }) {
                sort = it
                if (it == SpotSort.Distance) {
                    askForLocation.launch(arrayOf(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION))
                }
            }
            TextButton(onClick = { favoritesOnly = !favoritesOnly }) {
                Text(if (favoritesOnly) "★ Favourites" else "☆ Favourites")
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (recommended.isNotEmpty()) {
                item { Text("Recommended for you", style = MaterialTheme.typography.titleLarge) }
                items(recommended, key = { "recommended_${it.id}" }) { spot ->
                    RecommendedSpotCard(spot = spot, onClick = { onOpenDetails(spot.id) })
                }
                item { Text("All study spots", style = MaterialTheme.typography.titleLarge) }
            }
            if (visible.isEmpty()) {
                item { Text("No spots match. Try a different filter, or tap ☆ on a spot to save it.") }
            }
            items(visible, key = { it.id }) { spot ->
                SpotCard(
                    spot = spot,
                    distance = position?.let { formatDistance(spot.distanceFrom(it)) },
                    isFavorite = spot.id in favorites,
                    onToggleFavorite = { vm.toggleFavorite(spot.id) },
                    onClick = { onOpenDetails(spot.id) }
                )
            }
        }
    }
}

/** A button that opens a menu of options. */
@Composable
private fun <T> Picker(label: String, options: List<T>, optionLabel: (T) -> String, onPick: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { Text(label) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onPick(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun SpotCard(
    spot: StudySpot,
    distance: String?,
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
                        text = listOfNotNull(spot.ratingText, distance).joinToString(" • "),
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
                text = "Quiet • ${spot.ratingText}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
