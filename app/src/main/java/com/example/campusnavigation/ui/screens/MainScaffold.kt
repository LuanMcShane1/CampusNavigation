package com.example.campusnavigation.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.campusnavigation.ui.MainViewModel
import com.example.campusnavigation.ui.navigation.Routes

@Composable
fun MainScaffold(
    vm: MainViewModel,
    currentTab: String,
    onNavigateTab: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onLoggedOut: () -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == Routes.Home,
                    onClick = { onNavigateTab(Routes.Home) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentTab == Routes.Map,
                    onClick = { onNavigateTab(Routes.Map) },
                    icon = { Icon(Icons.Default.Map, contentDescription = "Map") },
                    label = { Text("Map") }
                )
                NavigationBarItem(
                    selected = currentTab == Routes.Profile,
                    onClick = { onNavigateTab(Routes.Profile) },
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { _ ->
        when (currentTab) {
            Routes.Home -> HomeScreen(vm = vm, modifier = Modifier, onOpenDetails = onOpenDetails)
            Routes.Map -> MapScreen(vm = vm, modifier = Modifier, onOpenDetails = onOpenDetails)
            Routes.Profile -> ProfileScreen(vm = vm, onLoggedOut = onLoggedOut)
        }
    }
}
