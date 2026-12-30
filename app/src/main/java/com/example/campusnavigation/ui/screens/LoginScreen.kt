package com.example.campusnavigation.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import com.example.campusnavigation.ui.MainViewModel

@Composable
fun LoginScreen(vm: MainViewModel, onGoToSignUp: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthForm(
        vm = vm,
        title = "Log in",
        submitLabel = "Log in",
        onSubmit = { vm.signIn(email, password) },
        otherLabel = "Create an account",
        onOther = onGoToSignUp
    ) {
        FormField("Email", email, { email = it }, KeyboardType.Email)
        FormField("Password", password, { password = it }, KeyboardType.Password)
    }
}
