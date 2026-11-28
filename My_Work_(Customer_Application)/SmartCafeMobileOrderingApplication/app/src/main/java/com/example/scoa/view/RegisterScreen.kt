package com.example.scoa.view

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.scoa.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen (viewModel: RegisterViewModel, navController: NavController) {
    // Initiate variables for registration credential storage
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var repeatPassword by rememberSaveable { mutableStateOf("") }
    var deliveryAddress by rememberSaveable { mutableStateOf("") }

    // Observes error message from ViewModel
    // Auto-updates when value change
    val loggedIn by viewModel.loggedIn.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    // Variable for acceptance of terms and conditions
    var acceptedTerms by rememberSaveable { mutableStateOf(false) }

    // Navigates to home screen when registration is successful
    // Not 100% sure if this is necessary
    LaunchedEffect(loggedIn) {
        if (loggedIn) {
            navController.navigate("home") {
                popUpTo("home") { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(10.dp)
    ){
        // Register screen layout
        Column (
            modifier = Modifier
                .padding(5.dp)
                .padding(top = 30.dp)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val textDefaults = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimary
            )

            Text ("Register", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField (
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name",color = MaterialTheme.colorScheme.onPrimary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                colors = textDefaults
            )

            OutlinedTextField (
                value = email,
                onValueChange = { email = it },
                label = { Text("Email",color = MaterialTheme.colorScheme.onPrimary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = textDefaults
            )

            OutlinedTextField (
                value = password,
                onValueChange = { password = it },
                label = { Text("Password",color = MaterialTheme.colorScheme.onPrimary) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = textDefaults
            )

            OutlinedTextField (
                value = repeatPassword,
                onValueChange = { repeatPassword = it },
                label = { Text("Repeat Password",color = MaterialTheme.colorScheme.onPrimary) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = textDefaults
            )

            DeliveryAddressField(
                value = deliveryAddress,
                onValueChange = { deliveryAddress = it },
                label = { Text("Delivery Address",color = MaterialTheme.colorScheme.onPrimary) },
                singleLine = true,
                colors = textDefaults,
            )

            if (error.isNotEmpty()) Text (text = error, color = MaterialTheme.colorScheme.error)

            /*
            * Accept terms and conditions portion
            * TODO
            * */
            // Checkbox to accept terms and conditions
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox (
                    checked = acceptedTerms,
                    onCheckedChange = { acceptedTerms = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.onPrimary,
                        uncheckedColor = MaterialTheme.colorScheme.onPrimary,
                        checkmarkColor = MaterialTheme.colorScheme.primary
                    )
                )

                Text("I agree to the Terms and Conditions")
            }

            // View privacy policy button
            Button (
                onClick = {navController.navigate("privacyPolicy")},
                modifier = Modifier.fillMaxWidth()
            ) { Text("View Privacy Policy") }


            // Register button
            Button (
                onClick = { viewModel.register(fullName, email, password, repeatPassword, deliveryAddress) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && acceptedTerms,
            ) {
                // Buffer icon while loading
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                else Text("Register")
            }

            // Displays clickable link to switch to login page
            Button (onClick = {
                navController.navigate("login") {

                    // Remove previous destinations from backstack
                    // (basically back button history)
                    popUpTo("home") { inclusive = true }

                    // Prevents multiple instances of home screen
                    launchSingleTop = true
                }
            }) { Text("Already have an account? Login here") }
        }
    }
}