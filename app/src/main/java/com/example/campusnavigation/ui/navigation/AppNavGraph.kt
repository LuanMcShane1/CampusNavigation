package com.example.campusnavigation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.campusnavigation.ui.AuthState
import com.example.campusnavigation.ui.MainViewModel
import com.example.campusnavigation.ui.screens.LoginScreen
import com.example.campusnavigation.ui.screens.SignUpScreen
import com.example.campusnavigation.ui.screens.SplashScreen
import com.example.campusnavigation.ui.screens.MainScaffold
import com.example.campusnavigation.ui.screens.SpotDetailsScreen

@Composable
fun AppNavGraph(vm: MainViewModel) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.Splash) {

        composable(Routes.Splash) {
            SplashScreen(
                onDone = {
                    when (vm.authState.value) {
                        is AuthState.LoggedIn -> nav.navigate(Routes.Home) {
                            popUpTo(Routes.Splash) { inclusive = true }
                        }

                        else -> nav.navigate(Routes.Login) {
                            popUpTo(Routes.Splash) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.Login) {
            LoginScreen(
                vm = vm,
                onLoginSuccess = {
                    nav.navigate(Routes.Home) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
                onGoToSignUp = { nav.navigate(Routes.SignUp) }
            )
        }

        composable(Routes.SignUp) {
            SignUpScreen(
                vm = vm,
                onSignUpSuccess = {
                    nav.navigate(Routes.Home) {
                        popUpTo(Routes.SignUp) { inclusive = true }
                    }
                },
                onBackToLogin = { nav.popBackStack() }
            )
        }

        // Bottom-nav scaffold hosts Home/Map/Profile
        composable(Routes.Home) {
            MainScaffold(
                vm = vm,
                currentTab = Routes.Home,
                onNavigateTab = { tab ->
                    if (tab != Routes.Home) {
                        nav.navigate(tab) { launchSingleTop = true }
                    }
                },
                onOpenDetails = { spotId -> nav.navigate(Routes.spotDetails(spotId)) },
                onLoggedOut = {
                    nav.navigate(Routes.Login) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Map) {
            MainScaffold(
                vm = vm,
                currentTab = Routes.Map,
                onNavigateTab = { tab ->
                    if (tab != Routes.Map) {
                        nav.navigate(tab) { launchSingleTop = true }
                    }
                },
                onOpenDetails = { spotId -> nav.navigate(Routes.spotDetails(spotId)) },
                onLoggedOut = {
                    nav.navigate(Routes.Login) {
                        popUpTo(Routes.Map) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Profile) {
            MainScaffold(
                vm = vm,
                currentTab = Routes.Profile,
                onNavigateTab = { tab ->
                    if (tab != Routes.Profile) {
                        nav.navigate(tab) { launchSingleTop = true }
                    }
                },
                onOpenDetails = { spotId -> nav.navigate(Routes.spotDetails(spotId)) },
                onLoggedOut = {
                    nav.navigate(Routes.Login) {
                        popUpTo(Routes.Profile) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "${Routes.SpotDetails}/{spotId}",
            arguments = listOf(navArgument("spotId") { type = NavType.StringType })
        ) { backStack ->
            val spotId = backStack.arguments?.getString("spotId") ?: return@composable
            SpotDetailsScreen(
                vm = vm,
                spotId = spotId,
                onBack = { nav.popBackStack() }
            )
        }
    }
}
