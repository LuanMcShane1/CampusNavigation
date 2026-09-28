package com.example.campusnavigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusnavigation.ui.MainViewModel
import com.example.campusnavigation.ui.theme.CampusNavigationTheme
import com.example.campusnavigation.ui.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusNavigationTheme {
                val vm: MainViewModel = viewModel()
                AppNavGraph(vm)
            }
        }
    }
}
