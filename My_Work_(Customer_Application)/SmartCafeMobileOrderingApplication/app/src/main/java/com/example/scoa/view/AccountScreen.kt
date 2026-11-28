package com.example.scoa.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.scoa.model.database.CafeDatabase
import com.example.scoa.theme.textDark
import com.example.scoa.viewmodel.AccountViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AccountScreen(viewModel: AccountViewModel, navController: NavController) {
    val db = CafeDatabase.getDatabase(LocalContext.current)
    val isEditing = viewModel.isEditing.collectAsState().value
    val spacerModifier = Modifier.padding(vertical = 10.dp)

    // Store new address input and user details
    val userDetails = viewModel.userDetails.collectAsState().value
    var address by remember { mutableStateOf("") }
    val error = viewModel.error.collectAsState().value

    LaunchedEffect(viewModel) {
        viewModel.getUserDetails(db.userDao())
        address = userDetails?.deliveryAddress ?: ""
    }

    AppScaffold(navController) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .imePadding().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = rememberVectorPainter(Icons.Default.AccountCircle),
                contentDescription = "Account",
                modifier = Modifier.size(100.dp),
                tint = textDark
            )

            Spacer(spacerModifier)

            // Load user details
            Text("Name: ${userDetails?.fullName}", color = textDark, fontSize = MaterialTheme.typography.bodyLarge.fontSize)
            Spacer(spacerModifier)
            Text("Email: ${userDetails?.email}", color = textDark, fontSize = MaterialTheme.typography.bodyLarge.fontSize)

            Spacer(spacerModifier)

            if (isEditing) {
                // Special field for delivery address autocompletion
                DeliveryAddressField(
                    modifier = Modifier.width(300.dp),
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("New Address", color = textDark, fontSize = MaterialTheme.typography.bodyLarge.fontSize) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textDark, unfocusedTextColor = textDark, focusedBorderColor = textDark, unfocusedBorderColor = textDark, focusedLabelColor = textDark, unfocusedLabelColor = textDark, cursorColor = textDark)
                )

                Spacer(spacerModifier)

                Button(onClick = {
                    viewModel.updateDeliveryAddress(db.userDao(), address)
                }) {
                    Text("Save", fontSize = MaterialTheme.typography.bodyLarge.fontSize)
                }
            } else {
                Text("Address: ${userDetails?.deliveryAddress}", color = textDark, fontSize = MaterialTheme.typography.bodyLarge.fontSize, textAlign = TextAlign.Center)

                Spacer(spacerModifier)

                Button(onClick = {
                    address = userDetails?.deliveryAddress ?: ""
                    viewModel.toggleEdit()
                }) {
                    Text("Edit address")
                }
            }

            Button(onClick = {
                FirebaseAuth.getInstance().signOut()
                navController.navigate("login") {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }) {
                Text("Logout")
            }

            Spacer(spacerModifier)

            // Delete account button here
            Button(onClick = {
                // Create popup to confirm deletion
                // Make user type their email address before confirming
            }) {
                Text("Delete account")
            }
        }

        if (error != "")
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Error") },
                text = { Text(error) },
                confirmButton = { Button(onClick = { viewModel.clearError() }) { Text("Dismiss") } },
            )
    }
}