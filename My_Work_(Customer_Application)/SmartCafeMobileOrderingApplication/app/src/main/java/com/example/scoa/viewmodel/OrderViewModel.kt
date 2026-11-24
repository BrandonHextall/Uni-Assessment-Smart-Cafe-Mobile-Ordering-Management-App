package com.example.scoa.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scoa.model.entity.OrderEntity
import com.example.scoa.model.entity.OrderItemEntity
import com.example.scoa.model.repository.OrderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _orderID = MutableStateFlow<Long?>(null)
    val orderID = _orderID.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    // Stores previous orders
    private val _orderHistory = MutableStateFlow<List<OrderEntity>>(emptyList())
    val orderHistory = _orderHistory.asStateFlow()

    // Stores contents of previous orders
    val _orderContents = MutableStateFlow<List<OrderItemEntity>>(emptyList())
    val orderContents: StateFlow<List<OrderItemEntity>> = _orderContents.asStateFlow()

    // Stores order data along with products
    // Used to reduce the number of times the app has to re-acquire order items from the database
    private val _ordersWithItems = MutableStateFlow<List<Pair<OrderEntity, List<OrderItemEntity>>>>(emptyList())
    val ordersWithItems = _ordersWithItems.asStateFlow()

    fun insertOrder() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = orderRepository.insertOrder()

                if (result != null) {
                    _orderID.value = result
                } else {
                    _error.value = "Unable to place order. Please try again."
                }
            } catch (e: Exception) {
                _error.value = "Something went wrong while placing your order."
            } finally {
                _isLoading.value = false
            }
            Log.d("ORDER_DEBUG", "All Orders: ${orderRepository.getAllOrders()}")
        }
    }

    fun loadOrderHistory() {
        viewModelScope.launch() {
            println("------------------------------ loadOrderHistory() ------------------------------")
            _isLoading.value = true
            try {
                _orderHistory.value = orderRepository.getOrdersByUserId()
                Log.d("ORDER_DEBUG", "orderHistory value: ${orderHistory.value}")
                _ordersWithItems.value = _orderHistory.value.map { order ->
                    val orderItems = orderRepository.getOrderItemsByOrderID(order.orderID)
                    Pair(order, orderItems)
                }
            } catch (e: Exception) {
                _orderHistory.value = emptyList()
                Log.e("ORDER_DEBUG", "Error loading order history: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Get order items by order ID
    suspend fun getOrderItems(orderID: Int): List<OrderItemEntity> {
        return orderRepository.getOrderItemsByOrderID(orderID)
    }
}