package com.example.campusnavigation.ui.navigation

object Routes {
    const val Splash = "splash"
    const val Login = "login"
    const val SignUp = "signup"
    const val Home = "home"
    const val Map = "map"
    const val Profile = "profile"
    const val SpotDetails = "spot"
    fun spotDetails(spotId: String) = "$SpotDetails/$spotId"
}
