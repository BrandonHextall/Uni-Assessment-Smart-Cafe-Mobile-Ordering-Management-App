package com.example.scoa.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.scoa.model.database.CafeDatabase
import com.example.scoa.model.entity.OrderEntity
import com.example.scoa.model.repository.OrderRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun OrderNotifications(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val db = CafeDatabase.getDatabase(context)
    val repo = remember (db) { OrderRepository(db.orderDao(), db.userDao(), db.cartDao(), db.productDao()) }

    val auth = remember { FirebaseAuth.getInstance() }
    var uid by remember { mutableStateOf(auth.currentUser?.uid) }

    // Update signed-in user if someone logs in/out
    // if the value of `auth` changes, this function will run
    DisposableEffect(auth) {
        val listnener = FirebaseAuth.AuthStateListener { uid = it.currentUser?.uid }
        auth.addAuthStateListener(listnener)
        onDispose { auth.removeAuthStateListener(listnener) }
    }

    // Clear banner when signed-in account changes
    var observedOrders by remember(uid) { mutableStateOf<List<OrderEntity>>(emptyList())}
    var message by remember(uid) { mutableStateOf<String?>(null) }

    // LaunchedEffect to observe the staus of orders
    LaunchedEffect(uid, repo) {
        if (uid == null) return@LaunchedEffect

        val previousStatuses = mutableMapOf<Int, String>()

        repo.observeOrdersByUid().collect { orders ->
            observedOrders = orders

            for (order in orders) {
                val previous = previousStatuses.put(order.orderID, order.orderStatus)

                // The first time we see an order, just remember its status
                if (previous != null && previous != order.orderStatus) {
                    message = "Order #${order.orderID}: ${order.orderStatus}"
                }
            }
        }
    }

    // LaunchedEffect to showcase order updates and notifications
    LaunchedEffect(uid, repo) {
        if (uid == null) return@LaunchedEffect

        val statuses = listOf(
            0L to "Confirmed",
            5L to "Preparing",
            12L to "Packing",
            22L to "Delivering",
            35L to "Delivered"
        )

        while (true) {
            val now = System.currentTimeMillis()

            for (order in observedOrders) {
                val currentStatus = statuses.indexOfFirst { it.second == order.orderStatus }
                if (currentStatus == -1 || currentStatus == statuses.lastIndex) continue

                // Order date is saved checkout time in milliseconds
                val secondsSinceCheckout = (now - order.orderDate) / 1_000L
                val nextStatus = statuses.indexOfLast { it.first <= secondsSinceCheckout }

                // Update only when order is due to move forward
                if (nextStatus > currentStatus) {
                    repo.updateOrderStatus(order.orderID, statuses[nextStatus].second)
                }
            }

            delay(1_000L)
        }
    }

    // Hide banner after four seconds
    LaunchedEffect(uid, message) {
        if (message != null) {
            delay(4_000L)
            message = null
        }
    }

    message?.let { text ->
        Text(
            text = text,
            modifier = modifier.background(MaterialTheme.colorScheme.primary).padding(12.dp),
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}