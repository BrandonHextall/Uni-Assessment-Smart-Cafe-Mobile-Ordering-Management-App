package com.example.scoa.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.scoa.viewmodel.LoginViewModel


@Composable
fun LoginScreen(
    // Receives authentication repository through constructor
    viewModel: LoginViewModel,
    navController: NavController
) {
    // Observes error message from ViewModel
    // Auto-updates when value change
    val loggedIn by viewModel.loggedIn.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    // Store inputs as variables
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Runs whenever login status changes
    // LaunchedEffect can run suspend(pausable) functions
    LaunchedEffect(loggedIn) {
        if (loggedIn) {
            // Navigate to home screen
            navController.navigate("home") {

                // Remove previous destinations from backstack
                //(basically back button history)
                popUpTo("login") { inclusive = true }

                // Prevents multiple instances of home screen
                launchSingleTop = true
            }
        }
    }

    Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
        // Login screen layout
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
            .padding(top = 40.dp, start = 10.dp, end = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Login", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)

            Spacer(modifier = Modifier.height(20.dp))

            // Email field
            OutlinedTextField(
                value = email,
                // When value changes, update variable to new value
                onValueChange = { email = it },
                label = { Text("Email",color = MaterialTheme.colorScheme.onPrimary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password",color = MaterialTheme.colorScheme.onPrimary) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Login button
            Button(
                onClick = { viewModel.login(email, password) },
                modifier = Modifier.width(150.dp),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                else Text("Login")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Clickable link to switch to register page
            Button(onClick = {
                navController.navigate("register") {
                    // Remove previous destinations from backstack
                    //(basically back button history)
                    popUpTo(0) { inclusive = true }

                    // Prevents multiple instances of home screen
                    launchSingleTop = true
                }
            }, modifier = Modifier.width(300.dp)) { Text("Don't have an account? Register here") }

            // Displays error message when one exists
            if (error.isNotEmpty()) Text(error)
        }
    }
}