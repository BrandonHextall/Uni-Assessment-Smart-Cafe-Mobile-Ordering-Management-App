package com.example.scoa.model.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.scoa.model.entity.OrderEntity
import com.example.scoa.model.entity.OrderItemEntity

@Dao
interface OrderDao {

    // -----------------------
    // ORDER OPERATIONS
    // -----------------------

    // Add order to database
    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    // Update order status
    @Query("UPDATE orders SET orderStatus = :newStatus WHERE orderID = :orderID")
    suspend fun updateOrderStatus(orderID: Int, newStatus: String)

    // Get order by order ID
    @Query("SELECT * FROM orders WHERE orderID = :orderID")
    suspend fun getOrderById(orderID: Int): OrderEntity?

    // Get order by User ID
    @Query("SELECT * FROM orders WHERE userID = :userID")
    suspend fun getOrdersByUserId(userID: Int): List<OrderEntity>

    // Get orders by their status
    @Query("SELECT * FROM orders WHERE orderStatus = :status")
    suspend fun getOrdersByStatus(status: String): List<OrderEntity>

    // -----------------------
    // ORDER ITEM OPERATIONS
    // -----------------------

    // Retrieve order items by order ID
    @Query("SELECT * FROM order_items WHERE orderID = :orderID")
    suspend fun getOrderItems(orderID: Int): List<OrderItemEntity>

    // Insert order items
    @Insert
    suspend fun insertOrderItems(orderItems: List<OrderItemEntity>)

    // Get every order item
    @Query("SELECT * FROM order_items")
    suspend fun getAllOrderItems(): List<OrderItemEntity>


    // -----------------------
    // TESTING ONLY
    // -----------------------
    // Retrieve all orders
    @Query("SELECT * FROM orders")
    suspend fun getAllOrders(): List<OrderEntity>
}