package com.example.campusnavigation.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campusnavigation.ui.MainViewModel

@Composable
fun ProfileScreen(
    vm: MainViewModel,
    onLoggedOut: () -> Unit
) {
    val profile by vm.profile.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Profile", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        Text("Name: ${profile?.name ?: "—"}", style = MaterialTheme.typography.bodyLarge)
        Text("Email: ${profile?.email ?: "—"}", style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                vm.signOut()
                onLoggedOut()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log out")
        }
    }
}
