package com.example.campusnavigation.data

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class StudySpot(
    val id: String = "",
    val name: String = "",
    val noiseLevel: String = "Moderate", // Quiet, Moderate, Loud
    val capacity: Int = 0,
    val openingHours: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val ratingAvg: Double = 0.0,
    val ratingCount: Int = 0
)

@IgnoreExtraProperties
data class SpotReview(
    val userId: String = "",
    val comment: String = "",
    val rating: Int = 0,
    val createdAt: Long = 0L
)
