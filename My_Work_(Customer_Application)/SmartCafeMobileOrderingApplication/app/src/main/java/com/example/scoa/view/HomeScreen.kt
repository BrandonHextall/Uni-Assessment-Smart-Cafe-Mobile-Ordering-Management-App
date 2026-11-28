package com.example.scoa.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.scoa.model.database.CafeDatabase
import com.example.scoa.model.entity.ProductEntity
import com.example.scoa.model.repository.CartRepository
import com.example.scoa.theme.typography
import com.example.scoa.utils.isAvailable
import com.example.scoa.viewmodel.CartViewModel
import com.example.scoa.viewmodel.HomeViewModel

/*
    Plan for menu:
    Each product only displays name and image on main menu

    Once clicked, a popup appears with more details
    Where the product can be added to cart

    if user is not logged in, a second popup appears asking if
    the user wants to log in or register
 */
var productQuantity = 1

private val categoryNames = mapOf(
    1 to "Sandwiches",
    2 to "Cold drinks",
    3 to "Hot drinks",
    4 to "Soup"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = viewModel()) {
    val context = LocalContext.current
    val db = CafeDatabase.getDatabase(context)

    // Observes ViewModel states.
    val products by viewModel.products.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    // Search menu variables
    var searchText by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<Int?>(null) }
    val query = searchText.trim()

    // Stores visible products based on search entry and category selection
    val visibleProducts = remember(products, query, selectedCategory) {
        products.filter { product ->
            val matchesCategory = selectedCategory == null || product.category == selectedCategory
            val matchesQuery = product.name.contains(query, ignoreCase = true) ||
                product.description.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    // Create CartViewModel and CartRepository
    val cartRepository = remember { CartRepository(db.cartDao(), db.productDao(), db.userDao()) }
    val cartViewModel = remember { CartViewModel(cartRepository) }

    // Variable for product popup
    var selectedProduct: ProductEntity? by remember { mutableStateOf<ProductEntity?>(null) }

    // Load products when the screen first appears
    LaunchedEffect(Unit) { viewModel.loadProducts() }

    // Display products here
    AppScaffold(navController) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Browse Products", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)

            // Search input field
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search menu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Row for filtering buttons
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // FilterChip is basically a selectable button that declares which item is to be used
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All") }
                )
                categoryNames.forEach { (id, name) ->
                    FilterChip(
                        selected = selectedCategory == id,
                        onClick = { selectedCategory = id },
                        label = { Text(name) }
                    )
                }
            }

            // Displays loading indicator.
            if (isLoading) CircularProgressIndicator()

            // Displays an error if retrieval fails.
            else if (error.isNotEmpty()) Text(text = error, color = MaterialTheme.colorScheme.error)

            // Displays a message if no products are found.
            else if (products.isEmpty()) Text("No products found")
            else if (visibleProducts.isEmpty()) Text("No products match your search and category.")

            // Displays retrieved products.
            else {
                MakeProductGrid(visibleProducts, onProductClick = { product -> selectedProduct = product })

                selectedProduct?.let { product ->
                    ProductPopup(
                        product = product,
                        cartViewModel = cartViewModel,
                        onDismiss = {
                            cartViewModel.resetAddState()
                            selectedProduct = null
                        }
                    )
                }
            }
        }
    }
}

// Creates grid where products are displayed
@Composable
fun MakeProductGrid(products: List<ProductEntity>, onProductClick:(ProductEntity) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        items(products) { product -> MakeProductCard(product, onClick = { onProductClick(product) }) }
    }
}

// Creates a card for each product
@Composable
fun MakeProductCard(product: ProductEntity, onClick:() -> Unit) {
    Surface(onClick = onClick) {
        Column(
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.primary)
                .fillMaxWidth()
        ) {
            val context = LocalContext.current

            // Gets image associated with Product
            val imageResource = remember(product.imageName) {
                context.resources.getIdentifier(
                    product.imageName,
                    "drawable",
                    context.packageName
                )
            }

            // If image is found, display it.
            if (imageResource != 0) {
                Image(
                    painter = painterResource(id = imageResource),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize().aspectRatio(1f)
                )
            }
            Text(
                text = product.name,
                textAlign = TextAlign.Center,
                style = typography.titleMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductPopup(product: ProductEntity, cartViewModel: CartViewModel, onDismiss:() -> Unit) {
    // LocalContext retrieves Android app resources like Drawable images, Strings, Colours and application information
    val context = LocalContext.current
    var quantity by rememberSaveable(product.productID) { mutableIntStateOf(1) }
    val available = product.isAvailable()
    val isLoading by cartViewModel.isLoading.collectAsStateWithLifecycle()
    val error by cartViewModel.error.collectAsStateWithLifecycle()
    val addSuccess by cartViewModel.addSuccess.collectAsStateWithLifecycle()

    // Close popup only after repository confirms that the item was added
    LaunchedEffect(addSuccess) { if (addSuccess) onDismiss() }

    // Gets image associated with Product
    val imageResource = remember(product.imageName) {
        context.resources.getIdentifier(
            product.imageName,
            "drawable",
            context.packageName
        )
    }
    AlertDialog(
        title = { product.name },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                // Add product to basket
                onClick = { cartViewModel.addToCart(product.productID, quantity, product.price) },
                enabled = !isLoading && available
            ) { Text(if (isLoading) "Adding..." else "Add to basket") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Dismiss") } },
        text = {
            Column() {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 10.dp)
                )
                Text(product.description)
                Image(
                    painter = painterResource(imageResource),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.3f).padding(0.dp, 10.dp)
                )
                Text("Price: £%.2f".format(product.price))
                Text(if (product.allergens.isEmpty()) "None" else "Allergens: ${product.allergens.joinToString(", ")}")
                Text("Availability: ${product.availability}")
                if (!available) Text("This product is not available right now.", color = MaterialTheme.colorScheme.error)
                if (error?.isNotEmpty() ?: false) Text(error ?: "", color = MaterialTheme.colorScheme.error)
                Text("Category: ${categoryNames[product.category] ?: "Other"}")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Quantity: ")

                    // Decrement button
                    IconButton(
                        onClick = { if (quantity > 1) quantity-- else quantity = 1 },
                        enabled = quantity > 1
                    ) { Text("-", fontSize = 25.sp) }

                    // Display quantity
                    Text(text = quantity.toString(), style = MaterialTheme.typography.titleMedium)

                    // Increment button
                    IconButton(onClick = { quantity++ }) { Text("+", fontSize = 25.sp) }
                }
            }
        }
    )
}