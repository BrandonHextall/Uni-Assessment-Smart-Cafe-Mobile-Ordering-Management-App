package com.example.scoa.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.scoa.model.database.CafeDatabase
import com.example.scoa.model.entity.OrderEntity
import com.example.scoa.model.entity.OrderItemEntity
import com.example.scoa.model.entity.ProductEntity
import com.example.scoa.model.repository.OrderRepository
import com.example.scoa.model.repository.ProductRepository
import com.example.scoa.viewmodel.OrderViewModel

@Composable
fun OrderHistoryScreen(navController: NavController) {
    AppScaffold(navController) { innerPadding ->
        val context = LocalContext.current
        val db = CafeDatabase.getDatabase(context)

        // Create OrderHistoryViewModel and OrderRepository
        val orderRepository = remember { OrderRepository(db.orderDao(), db.userDao(), db.cartDao(), db.productDao())}
        val orderViewModel = remember { OrderViewModel(orderRepository) }

        val productRepo = remember { ProductRepository(db.productDao()) }

        // Load order history when screen first appears
        LaunchedEffect(Unit) {
            //orderViewModel.loadOrderHistory()
            orderViewModel.observeOrderHistory()
        }
        DisplayOrderHistory(orderViewModel, productRepo, innerPadding)
    }
}

@Composable
fun DisplayOrderHistory(viewModel: OrderViewModel, productRepo: ProductRepository, paddingValues: PaddingValues) {
    val orderHistory by viewModel.orderHistory.collectAsState()
    LazyColumn(
        modifier = Modifier.padding(paddingValues).padding(horizontal = 5.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Order History", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineMedium)
        }

        items(orderHistory.size) { order ->
            val order = orderHistory[order]
            var orderItems by remember(order.orderID) { mutableStateOf(emptyList<OrderItemEntity>()) }
            LaunchedEffect(orderItems) {
                orderItems = viewModel.getOrderItems(order.orderID)
            }
            CreateOrderCard(order, orderItems, viewModel, productRepo)
        }
    }
}

@Composable
fun CreateOrderCard(order: OrderEntity, items: List<OrderItemEntity>, orderVM: OrderViewModel, productRepo: ProductRepository) {
    // display order items
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(RoundedCornerShape(10.dp))
            .background(color = MaterialTheme.colorScheme.primary),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Order date column
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp)) {

            // Converting order date from Long to date
            val date = java.util.Date(order.orderDate)
            val format = java.text.SimpleDateFormat("dd/MM/yyyy")
            val formattedDate = format.format(date)
            Text("Date: $formattedDate", color = MaterialTheme.colorScheme.onPrimary)
        }

        // Delivery address column
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp)) {
            Text("Address: ${order.deliveryAddress}", color = MaterialTheme.colorScheme.onPrimary, textAlign = TextAlign.Center)
        }

        // Order details row
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp)) {

            Text("ID: ${order.orderID}", color = MaterialTheme.colorScheme.onPrimary)
            Text("Status: ${order.orderStatus}", color = MaterialTheme.colorScheme.onPrimary)
            Text("Total: £${order.orderTotal}", color = MaterialTheme.colorScheme.onPrimary)
        }

        // Order items
        items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    //.border(1.dp, MaterialTheme.colorScheme.onPrimary, shape = RoundedCornerShape(10.dp))
                    //.background(color = MaterialTheme.colorScheme.primary),
                ,horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Get product from product ID
                var product: ProductEntity by remember { mutableStateOf(ProductEntity(0, "", "", "", 0.0, "", 0, emptyList())) }
                LaunchedEffect(item.productID) {
                    product = productRepo.getProductById(item.productID)!!
                }
                val context = LocalContext.current
                val imageResource = context.resources.getIdentifier(
                    product.imageName,
                    "drawable",
                    LocalContext.current.packageName
                )
                if (imageResource != 0) {
                    Image(
                        painter = painterResource(imageResource),
                        contentDescription = product.name,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .weight(2f)
                    )
                }
                Text(product.name, modifier = Modifier.weight(8f), color = MaterialTheme.colorScheme.onPrimary)
                Text(item.quantity.toString(), modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onPrimary)
                Text("£%.2f".format(item.price), modifier = Modifier.weight(2f), color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}