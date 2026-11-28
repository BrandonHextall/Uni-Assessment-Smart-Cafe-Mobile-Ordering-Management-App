package com.example.scoa.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoa.model.database.CafeDatabase
import com.example.scoa.model.database.ProductDao
import com.example.scoa.model.entity.CartItemEntity
import com.example.scoa.model.entity.ProductEntity
import com.example.scoa.model.entity.UserEntity
import com.example.scoa.model.repository.CartRepository
import com.example.scoa.model.repository.OrderRepository
import com.example.scoa.model.repository.UserRepository
import com.example.scoa.theme.*
import com.example.scoa.viewmodel.AccountViewModel
import com.example.scoa.viewmodel.CartViewModel
import com.example.scoa.viewmodel.OrderViewModel

@Composable
fun CheckoutScreen(navController: NavController) {
    // Allows access to app's database
    val context = LocalContext.current
    val db = CafeDatabase.getDatabase(context)

    // Create ViewModels and Repositories
    val cartRepository = remember { CartRepository(db.cartDao(), db.productDao(), db.userDao()) }
    val userRepository = remember { UserRepository(db.userDao(), db.cartDao()) }
    val cartViewModel = remember { CartViewModel(cartRepository) }
    val orderRepository = remember { OrderRepository(db.orderDao(), db.userDao(), db.cartDao(), db.productDao()) }
    val orderViewModel = remember { OrderViewModel(orderRepository) }
    val accountViewModel = remember { AccountViewModel() }

    // Observe ViewModels so the screen updates when the order or account changes
    val orderID = orderViewModel.orderID.collectAsState().value
    val isLoading = orderViewModel.isLoading.collectAsState().value
    val userDetails = accountViewModel.userDetails.collectAsState().value
    val isEditing = accountViewModel.isEditing.collectAsState().value
    val error = orderViewModel.error.collectAsState().value

    // Create DAO
    val productDao = remember { db.productDao() }

    var address by remember { mutableStateOf("") }
    val userCart = cartViewModel.cartContents.collectAsState().value

    // Load cart contents when screen first appears
    LaunchedEffect(Unit) {
        cartViewModel.loadCart()
        // Load saved delivery address for order summary
        accountViewModel.getUserDetails(userDao = db.userDao())
    }

    // Navigate to confirmation screen when orderID is successfully returned
    LaunchedEffect(orderID) {
        if (orderID != null) {
            navController.navigate("confirmation/$orderID") {
                // Remove checkout from back stack when order is placed
                popUpTo("checkout") { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Order Summary",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )


        DisplayOrderSummary(cart = userCart, dao = productDao, cartVM = cartViewModel, orderVM = orderViewModel, accountVM = accountViewModel, db = db, user = userRepository , navController = navController, userDetails = userDetails)
        // List of products in cart without the image and buttons
        // All items will have their details displayed in their own singular row


        // Total goes here (including delivery fee and other stuffs)

        // Delivery address goes here (also use button to change address)
        // Checkbox to save new address to profile

        // Button to confirm order

        if (error != "" && error != null)
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Error") },
                text = { Text(error) },
                confirmButton = { Button(onClick = { accountViewModel.clearError() }) { Text("Dismiss") } },
            )
    }
}

@Composable
fun DisplayOrderSummary(cart: List<CartItemEntity>, dao: ProductDao, cartVM: CartViewModel, orderVM: OrderViewModel, accountVM: AccountViewModel, db: CafeDatabase, user: UserRepository, navController: NavController, userDetails: UserEntity?) {
    // Fees incurred through the app
    val fees = mapOf(
        "Delivery" to 1.5,
        "Service" to 0.5,
        "Processing" to 0.75
    )

    // Calculate product subtotal using ProductDao
    var subtotal by remember { mutableStateOf(0.0) }
    // Recalculate subtotal when cart changes
    LaunchedEffect(cart) { subtotal = cart.sumOf { item -> (dao.getProductById(item.productID)?.price ?: 0.0) * item.quantity } }

    val orderTotal = subtotal + fees.values.sum()
    val isLoading = orderVM.isLoading.collectAsState().value
    val isEditing = accountVM.isEditing.collectAsState().value
    val error = accountVM.error.collectAsState().value
    var address by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp, 16.dp, 16.dp, 50.dp)) {
        // Scrollable section
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Delivery address
            item {
                if (isEditing) {
                    DeliveryAddressField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("New Address") }
                    )
                    Button(onClick = {
                        accountVM.updateDeliveryAddress(db.userDao(), address)
                    }) {
                        Text("Save")
                    }
                    if (error.isNotEmpty()) {
                        Text(error, color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Text(
                        "Delivery address: ${userDetails?.deliveryAddress}"
                    )
                    Button(onClick = {
                        address = userDetails?.deliveryAddress ?: ""
                        accountVM.toggleEdit()
                    }) {
                        Text("Edit Address")
                    }
                }
            }

            // Item heading
            item {
                Text(
                    "Your items",
                    modifier = Modifier.padding(top = 10.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // Column headings
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Name",
                        color = textDark,
                        modifier = Modifier.weight(6.7f)
                    )

                    Text(
                        "Price",
                        color = textDark,
                        modifier = Modifier.weight(1.5f),
                    )

                    Text(
                        "Qty",
                        color = textDark,
                        modifier = Modifier.weight(1.1f),
                    )

                    Text(
                        "Total",
                        color = textDark,
                        modifier = Modifier.weight(1.5f)
                    )
                }
            }

            // Cart product display
            items(cart.size, key = { cart[it].productID }) { product ->
                DisplayItemSummary(item = cart[product], dao = dao, viewModel = cartVM)
            }

            // Subtotal display
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Subtotal: £%.2f".format(subtotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            // Separator
            item {
                Text(
                    "------------------------------------",
                    modifier = Modifier,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // Individual fees
            items(fees.toList()) { fee ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(fee.first + " Fee", color = MaterialTheme.colorScheme.onPrimary)
                    Text("£%.2f".format(fee.second), color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }

        // Order total and confirm order button
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Order total
            Text(
                "Order Total: £%.2f".format(orderTotal),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )

            // Confirm and Cancel buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Cancel
                Button(onClick = {
                    navController.navigate("cart")
                }) {
                    Text("Cancel Order",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                // Confirm
                Button(
                    onClick = { orderVM.insertOrder() },
                    enabled = !isLoading && cart.isNotEmpty()
                ) {
                    Text(if (isLoading) "Placing Order..." else "Confirm Order",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun DisplayItemSummary(item: CartItemEntity, dao: ProductDao, viewModel: CartViewModel) {
    var product by remember { mutableStateOf<ProductEntity?>(null) }
    LaunchedEffect(item.productID) { product = dao.getProductById(item.productID) }
    val currentProd = product
    if (currentProd != null) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                //horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val textDark = MaterialTheme.colorScheme.onPrimary

                // Product name
                Text(
                    currentProd.name,
                    color = textDark,
                    modifier = Modifier.weight(6.7f)
                )

                // Product price
                Text(
                    "£%.2f".format(currentProd.price),
                    color = textDark,
                    modifier = Modifier.weight(1.5f),
                    textAlign = TextAlign.Start
                )

                // Product quantity
                Text(
                    item.quantity.toString(),
                    color = textDark,
                    modifier = Modifier.weight(1.1f),
                )

                // Total price for that product
                Text(
                    "£%.2f".format(currentProd.price * item.quantity),
                    color = textDark,
                    modifier = Modifier.weight(1.5f)
                )
            }
        }
    }
}