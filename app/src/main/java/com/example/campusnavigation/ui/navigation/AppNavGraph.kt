package com.example.campusnavigation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.campusnavigation.ui.AuthState
import com.example.campusnavigation.ui.MainViewModel
import com.example.campusnavigation.ui.screens.LoginScreen
import com.example.campusnavigation.ui.screens.MainScaffold
import com.example.campusnavigation.ui.screens.SignUpScreen
import com.example.campusnavigation.ui.screens.SplashScreen
import com.example.campusnavigation.ui.screens.SpotDetailsScreen

private val signedOutScreens = setOf(Routes.Login, Routes.SignUp)

@Composable
fun AppNavGraph(vm: MainViewModel) {
    val nav = rememberNavController()
    val auth by vm.authState.collectAsState()
    val screen = nav.currentBackStackEntryAsState().value?.destination?.route

    // One place decides which side of the login the user is on
    LaunchedEffect(auth, screen) {
        when {
            screen == null || screen == Routes.Splash -> Unit
            auth is AuthState.LoggedIn && screen in signedOutScreens -> nav.restartAt(Routes.Home)
            auth is AuthState.LoggedOut && screen !in signedOutScreens -> nav.restartAt(Routes.Login)
        }
    }

    NavHost(navController = nav, startDestination = Routes.Splash) {
        composable(Routes.Splash) {
            SplashScreen(onDone = {
                nav.restartAt(if (vm.authState.value is AuthState.LoggedIn) Routes.Home else Routes.Login)
            })
        }
        composable(Routes.Login) {
            LoginScreen(vm = vm, onGoToSignUp = { vm.clearError(); nav.navigate(Routes.SignUp) })
        }
        composable(Routes.SignUp) {
            SignUpScreen(vm = vm, onBackToLogin = { vm.clearError(); nav.popBackStack() })
        }
        for (tab in listOf(Routes.Home, Routes.Map, Routes.Profile)) {
            composable(tab) {
                MainScaffold(
                    vm = vm,
                    currentTab = tab,
                    onNavigateTab = { target ->
                        nav.navigate(target) {
                            popUpTo(Routes.Home)
                            launchSingleTop = true
                        }
                    },
                    onOpenDetails = { spotId -> nav.navigate(Routes.spotDetails(spotId)) }
                )
            }
        }
        composable("${Routes.SpotDetails}/{spotId}") { entry ->
            SpotDetailsScreen(
                vm = vm,
                spotId = entry.arguments?.getString("spotId").orEmpty(),
                onBack = { nav.popBackStack() }
            )
        }
    }
}

/** Opens a screen with nothing behind it, so Back can't return to a page from before logging in or out. */
private fun NavHostController.restartAt(route: String) = navigate(route) {
    popUpTo(graph.id) { inclusive = true }
}
