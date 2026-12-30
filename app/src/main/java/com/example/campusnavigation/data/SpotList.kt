package com.example.campusnavigation.data

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * The rules for the study spot list. Plain Kotlin with no Android code,
 * so they can be tested without a phone.
 */

data class Position(val latitude: Double, val longitude: Double)

enum class SpotSort(val label: String) { Name("Name"), Rating("Rating"), Distance("Distance") }

/** Straight-line distance in metres (haversine formula). */
fun StudySpot.distanceFrom(from: Position): Double {
    val earthRadius = 6_371_000.0
    val dLat = Math.toRadians(latitude - from.latitude)
    val dLon = Math.toRadians(longitude - from.longitude)
    val a = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(from.latitude)) * cos(Math.toRadians(latitude)) * sin(dLon / 2).pow(2)
    return 2 * earthRadius * asin(sqrt(a))
}

fun formatDistance(metres: Double): String =
    if (metres < 1000) "${(metres / 10).roundToInt() * 10} m" else "%.1f km".format(metres / 1000)

fun List<StudySpot>.filterAndSort(
    noise: String?,
    onlyIds: Set<String>?,
    sort: SpotSort,
    position: Position?
): List<StudySpot> {
    val filtered = filter { (noise == null || it.noiseLevel == noise) && (onlyIds == null || it.id in onlyIds) }
    return when {
        sort == SpotSort.Rating -> filtered.sortedByDescending { it.ratingAvg }
        sort == SpotSort.Distance && position != null -> filtered.sortedBy { it.distanceFrom(position) }
        else -> filtered.sortedBy { it.name }
    }
}

/** The best-rated quiet spots. Empty until somebody has rated one. */
fun List<StudySpot>.recommended(): List<StudySpot> =
    filter { it.noiseLevel == "Quiet" && it.ratingCount > 0 }
        .sortedByDescending { it.ratingAvg }
        .take(2)

/** Works out each spot's rating from its reviews. */
fun List<StudySpot>.withRatings(reviews: Map<String, List<SpotReview>>): List<StudySpot> = map { spot ->
    val ratings = reviews[spot.id].orEmpty().map { it.rating }
    spot.copy(ratingAvg = if (ratings.isEmpty()) 0.0 else ratings.average(), ratingCount = ratings.size)
}
