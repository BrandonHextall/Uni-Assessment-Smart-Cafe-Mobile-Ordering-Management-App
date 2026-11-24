package com.example.scoa.model.repository

import android.util.Log
import androidx.room3.Index
import androidx.room3.Query
import com.example.scoa.model.database.CafeDatabase
import com.example.scoa.model.database.CartDao
import com.example.scoa.model.database.OrderDao
import com.example.scoa.model.database.ProductDao
import com.example.scoa.model.entity.OrderEntity
import com.google.firebase.auth.FirebaseAuth
import com.example.scoa.model.database.UserDao
import com.example.scoa.model.entity.CartItemEntity
import com.example.scoa.model.entity.OrderItemEntity
import com.example.scoa.model.entity.ProductEntity

class OrderRepository (
    private val orderDao: OrderDao,
    private val userDao: UserDao,
    private val cartDao: CartDao,
    private val productDao: ProductDao
) {

    // Insert order
    suspend fun insertOrder(): Long? {


        // Get currently logged-in Firebase user
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return null

        // Find local user using Firebase UID
        val user = userDao.getUserByUid(firebaseUser.uid)
        //val user = db.userDao().getUserByUid(firebaseUser.uid) ?: return null

        // Find user's cart
        val cart = cartDao.getCartByUserId(user?.userID ?: return null) ?: return null

        // Get all items in cart
        val cartItems = cartDao.getCartItems(cart.cartID)

        if (cartItems.isEmpty()) return null

        // Retrieve product information
        val products = mutableListOf<Pair<CartItemEntity, ProductEntity>>()

        for (item in cartItems) {

            val product = productDao.getProductById(item.productID) ?: return null

            // Stop if product cannot be found
            products.add(item to product)
        }

        // Calculate product subtotal
        val subtotal = products.sumOf { (item, product) -> product.price * item.quantity }

        // Calculate additional fees
        val deliveryFee = 1.50
        val serviceFee = 0.50
        val processingFee = 0.75

        val totalPrice = subtotal + deliveryFee + serviceFee + processingFee

        // Create new order
        val order = OrderEntity(
            userID = user.userID,
            orderDate = System.currentTimeMillis(),
            orderTotal = totalPrice,
            orderStatus = "Confirmed"
        )

        // Insert order and retrieve generated ID
        val orderID = orderDao.insertOrder(order)

        // Create order items
        val orderItems = products.map { (item, product) ->

            OrderItemEntity(
                orderID = orderID.toInt(),
                productID = item.productID,
                quantity = item.quantity,
                price = product.price
            )
        }

        // Insert order items
        orderDao.insertOrderItems(orderItems)

        // Clear cart
        cartDao.clearCart(cart.cartID)

        Log.d("ORDER_DEBUG", "Order Items: $orderItems")

        // Return generated order ID
        return orderID
    }

    // Retrieve all products belonging to an order
    suspend fun getOrderItemsByOrderID(orderID: Int): List<OrderItemEntity> {
        println("------------------------------- getOrderItemsByOrderID -------------------------------")

        // Initialise variables
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return emptyList()
        Log.d("CART_DEBUG", "Firebase user: $firebaseUser")
        val uid = firebaseUser.uid
        Log.d("CART_DEBUG", "Firebase UID: $uid")
        val user = userDao.getUserByUid(uid) ?: return emptyList()
        Log.d("CART_DEBUG", "User: $user")
        val localID = user.userID
        Log.d("CART_DEBUG", "Local ID: $localID")
        val order = orderDao.getOrderById(orderID) ?: return emptyList()

        // Validate that orderID belongs to current user
        if (order.userID != localID) return emptyList()

        println("------------------------------------------------------------------------------------------")
        return orderDao.getOrderItems(orderID)
    }

    suspend fun updateOrderStatus(orderID: Int, newStatus: String) {
        orderDao.updateOrderStatus(orderID, newStatus)
    }

    // Get order by order ID
    suspend fun getOrderById(orderID: Int): OrderEntity? {
        return orderDao.getOrderById(orderID)
    }

    // Get order by User ID
    suspend fun getOrdersByUserId(): List<OrderEntity> {
        println("------------------------------- getOrdersByUserID -------------------------------")
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?: return emptyList()
        Log.d("ORDER_DEBUG", "Firebase user: $firebaseUser")
        val uid = firebaseUser.uid
        Log.d("ORDER_DEBUG", "Firebase UID: $uid")
        val user = userDao.getUserByUid(uid) ?: return emptyList()
        Log.d("ORDER_DEBUG", "User: $user")
        val localID = user.userID
        Log.d("ORDER_DEBUG", "Local ID: $localID")
        return orderDao.getOrdersByUserId(localID)

    }

    // Get orders by their status
    suspend fun getOrdersByStatus(status: String): List<OrderEntity> {
        return orderDao.getOrdersByStatus(status)
    }

    // -----------------------
    // TESTING ONLY
    // -----------------------
    // Retrieve all orders
    suspend fun getAllOrders(): List<OrderEntity> {
        return orderDao.getAllOrders()
    }
}