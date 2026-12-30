package com.example.campusnavigation.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import com.example.campusnavigation.ui.MainViewModel

@Composable
fun SignUpScreen(vm: MainViewModel, onBackToLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthForm(
        vm = vm,
        title = "Create an account",
        submitLabel = "Create account",
        onSubmit = { vm.signUp(name, email, password) },
        otherLabel = "Back to log in",
        onOther = onBackToLogin
    ) {
        FormField("Name", name, { name = it })
        FormField("Email", email, { email = it }, KeyboardType.Email)
        FormField("Password", password, { password = it }, KeyboardType.Password)
    }
}
