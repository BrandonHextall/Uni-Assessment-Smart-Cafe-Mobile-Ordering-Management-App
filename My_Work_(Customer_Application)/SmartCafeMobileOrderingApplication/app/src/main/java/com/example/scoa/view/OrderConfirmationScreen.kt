package com.example.scoa.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.scoa.model.database.CafeDatabase
import com.example.scoa.model.entity.OrderEntity
import com.example.scoa.model.entity.OrderItemEntity
import com.example.scoa.model.repository.OrderRepository
import com.example.scoa.theme.textDark

@Composable
fun OrderConfirmationScreen(navController: NavController, orderID: Int) {
    val context = LocalContext.current
    val db = CafeDatabase.getDatabase(context)
    val productDao = remember { db.productDao() }
    val repo = remember(db, productDao) { OrderRepository(db.orderDao(), db.userDao(), db.cartDao(), productDao) }

    var order by remember(orderID) { mutableStateOf<OrderEntity?>(null) }
    var items by remember(orderID) { mutableStateOf<List<Pair<OrderItemEntity, String>>>(emptyList()) }
    var message by remember(orderID) { mutableStateOf("Loading order...") }

    LaunchedEffect(orderID) {
        try {
            // Checks that the order belongs to the current user
            val orderItems = repo.getOrderItemsByOrderID(orderID)
            if (orderItems.isEmpty()) {
                message = "No order found with ID $orderID"
                return@LaunchedEffect
            }

            // Order item stores quantity and price. Look up product name
            items = orderItems.map { item ->
                val product = productDao.getProductById(item.productID)
                item to (product?.name ?: "Unknown Product")
            }

            order = repo.getOrderById(orderID)
            if (order == null) message = "Cound not load order details."
        } catch (e: Exception) {
            throw e
        } catch (_: Exception) {
            message = "Error loading order details."
        }
    }

    AppScaffold(navController) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(paddingValues).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Order Confirmation", style = MaterialTheme.typography.headlineMedium, color = textDark)
            Text("Your order has been placed successfully!", style = MaterialTheme.typography.bodyMedium, color = textDark)

            val savedOrder = order
            if (savedOrder == null) Text(message, style = MaterialTheme.typography.bodyMedium, color = textDark)
            else {
                val date = java.util.Date(savedOrder.orderDate)
                val format = java.text.SimpleDateFormat("dd/MM/yyyy")
                val formattedDate = format.format(date)
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Order placed on $formattedDate", style = MaterialTheme.typography.bodyMedium, color = textDark)
                    Text("Order ID: ${savedOrder.orderID}", style = MaterialTheme.typography.bodyMedium, color = textDark)
                }
                HorizontalDivider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Delivery Address:", style = MaterialTheme.typography.bodyMedium, color = textDark)
                    Text(savedOrder.deliveryAddress, style = MaterialTheme.typography.bodyMedium, color = textDark)
                }

                HorizontalDivider()

                items.forEach { (item, productName) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${item.quantity} x $productName",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textDark
                        )
                        Text("£%.2f".format(item.price * item.quantity), style = MaterialTheme.typography.bodyMedium, color = textDark)
                    }
                }

                HorizontalDivider()

                val totalFees = 2.75
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Fees:", style = MaterialTheme.typography.bodyMedium, color = textDark)
                    Text("£%.2f".format(totalFees), style = MaterialTheme.typography.bodyMedium, color = textDark)
                }

                HorizontalDivider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total: £%.2f".format(savedOrder.orderTotal), style = MaterialTheme.typography.titleMedium, color = textDark)
                    Text("£%.2f".format(savedOrder.orderTotal), style = MaterialTheme.typography.titleMedium, color = textDark)
                }
            }

            Button(onClick = { navController.navigate("home") }) { Text("Back to Home") }
        }
    }
}