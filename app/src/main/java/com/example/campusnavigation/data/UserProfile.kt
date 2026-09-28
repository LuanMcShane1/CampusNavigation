package com.example.campusnavigation.data

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val name: String = ""
)
