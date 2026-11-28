package com.example.scoa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scoa.model.entity.CartItemEntity
import com.example.scoa.model.entity.ProductEntity
import com.example.scoa.model.repository.CartRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class CartViewModel (private val cartRepository: CartRepository): ViewModel() {
    // Tracks whether product was successfully added
    private val _addSuccess = MutableStateFlow<Boolean>(false)
    val addSuccess: StateFlow<Boolean> = _addSuccess.asStateFlow()

    // Holds error values#
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()


    // Tracks whether the operation is currently running
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Stores cart data
    private val _cartContents = MutableStateFlow<List<CartItemEntity>>(emptyList())
    val cartContents: StateFlow<List<CartItemEntity>> = _cartContents.asStateFlow()

    // Stores cart data along with products
    // Used to reduce the number of times the app has to re-acquire menu items from the database
    private val _cartItemsWithProducts = MutableStateFlow<List<Pair<CartItemEntity, ProductEntity>>>(emptyList())
    val cartItemsWithProducts = _cartItemsWithProducts.asStateFlow()

    fun addToCart(productID: Int, quantity: Int, price: Double) {
        // Set loading before launching so a quick second tap is ignored
        if (quantity < 1 || _isLoading.value) return
        _isLoading.value = true
        resetAddState()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _addSuccess.value = cartRepository.addToCart(productID, quantity, price)

                if (!_addSuccess.value) _error.value = "Could not add this item. Please check its availability and that you are signed in."

            // Throws error if coroutine is cancelled
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadCart() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
                _cartContents.value = cartRepository.getCartItemsByCartID()

            } catch (e: Exception) {
                _cartContents.value = emptyList()
            } finally {
                _isLoading.value = false
                _cartItemsWithProducts.value = cartRepository.getCartItemsWithProducts(_cartContents.value)
            }
        }
    }

    fun removeFromCart(prodID: Int) {
        viewModelScope.launch {
            try {
                cartRepository.removeFromCart(prodID)
                loadCart()
            } catch (e: Exception) {
            }
        }
    }

    // Increments quantity
    fun incrementQuantity(item: CartItemEntity) {
        viewModelScope.launch {
            try {
                cartRepository.updateCartItemQuantity(item.cartID, item.productID, item.quantity + 1)
                loadCart()
            } catch (e: Exception) {
            }
        }
    }

    // Decrements quantity
    fun decrementQuantity(item: CartItemEntity) {
        viewModelScope.launch {
            try {
                if (item.quantity > 1) {
                    cartRepository.updateCartItemQuantity(item.cartID, item.productID, item.quantity - 1)
                    loadCart()
                }
            } catch (e: Exception) {
            }
        }
    }

    // Resets result after displaying feedback
    fun resetAddState() {
        _addSuccess.value = false
        _error.value = null
    }
}