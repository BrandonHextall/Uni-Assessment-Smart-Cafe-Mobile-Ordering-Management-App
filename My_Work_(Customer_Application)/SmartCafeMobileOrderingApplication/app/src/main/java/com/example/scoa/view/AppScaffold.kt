package com.example.scoa.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.scoa.model.authentication.FirebaseManager
import com.example.scoa.model.database.CafeDatabase
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppScaffold(
    navController: NavController,
    content: @Composable (PaddingValues) -> Unit
) {
    val firebase = remember { FirebaseManager() }
    val loggedIn = firebase.isUserLoggedIn()
    var expanded by remember { mutableStateOf(false) }

    // Temporary for user logging
    val context = LocalContext.current
    val userDao = remember { CafeDatabase.getDatabase(context).userDao() }
    val cartDao = remember { CafeDatabase.getDatabase(context).cartDao() }

    // Bottom bar of page
    Scaffold(

        bottomBar = {
            BottomAppBar(containerColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp, 0.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Profile button and dropdown
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                navController.navigate(if (loggedIn) "account" else "login")
                            }, modifier = Modifier.size(50.dp)) {
                            Icon(
                                painter = rememberVectorPainter(Icons.Default.AccountBox),
                                contentDescription = "Account",
                                modifier = Modifier.size(50.dp)
                            )
                        }
                        Text("Profile")
                    }

                    // Menu button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                // Navigate to menu page
                                navController.navigate("home") {
                                    popUpTo(0) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.size(50.dp)
                        ) {
                            Icon(
                                painter = rememberVectorPainter(Icons.Default.Coffee),
                                contentDescription = "Localized description",
                                modifier = Modifier.size(50.dp)
                            )
                        }
                        Text("Menu")
                    }

                    // Orders button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                if (!loggedIn) navController.navigate("login")
                                else navController.navigate("orders")
                            },
                            modifier = Modifier.size(50.dp)
                        ) {
                            Icon(
                                painter = rememberVectorPainter(Icons.Default.Receipt),
                                contentDescription = "Localized description",
                                modifier = Modifier.size(50.dp)
                            )
                        }
                        Text("Orders")
                    }

                    // Cart button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = {
                            // Navigate to cart page
                            if (!loggedIn) navController.navigate("login")
                            else navController.navigate("cart")
                        }) {
                            Icon(
                                painter = rememberVectorPainter(Icons.Default.ShoppingCart),
                                contentDescription = "Localized description",
                                modifier = Modifier.size(50.dp)
                            )
                        }
                        Text("Cart")
                    }
                }
            }
        }
    ) { innerPadding ->
        content(innerPadding)
    }
}