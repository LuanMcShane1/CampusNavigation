package com.example.campusnavigation.data

import com.google.firebase.database.IgnoreExtraProperties

data class StudySpot(
    val id: String,
    val name: String,
    val noiseLevel: String, // Quiet, Moderate, Loud
    val capacity: Int,
    val openingHours: String,
    val latitude: Double,
    val longitude: Double,
    val ratingAvg: Double = 0.0,
    val ratingCount: Int = 0
) {
    val ratingText: String
        get() = if (ratingCount == 0) "No ratings yet" else "%.1f ★ (%d)".format(ratingAvg, ratingCount)
}

@IgnoreExtraProperties
data class SpotReview(
    val userId: String = "",
    val comment: String = "",
    val rating: Int = 0,
    val createdAt: Long = 0L
)
