package com.example.scoa.view

import android.icu.text.CaseMap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.scoa.theme.textDark

@Composable
fun OrderConfirmationScreen(navController: NavController, orderID: Int) {
    AppScaffold(navController) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Order Confirmation", style = MaterialTheme.typography.headlineMedium, color = textDark)
            Text("Your order has been placed successfully!", style = MaterialTheme.typography.bodyMedium, color = textDark)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Order ID: $orderID", style = MaterialTheme.typography.bodyMedium, color = textDark)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate("home") }) {
                Text("Back to Home")
            }

            /* Order details
            Order number
            date
            items
            total
            Home button
             */
        }
    }
}