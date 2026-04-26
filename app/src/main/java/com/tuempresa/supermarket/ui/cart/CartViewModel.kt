package com.tuempresa.supermarket.ui.cart

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.tuempresa.supermarket.domain.model.CartItem

@HiltViewModel
class CartViewModel @Inject constructor() : ViewModel() {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    var lastOrderItems: List<CartItem> = emptyList()
    var lastOrderTotal: Double = 0.0

    fun addToCart(item: CartItem) {
        val current = _cartItems.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.product.id == item.product.id }
        if (existingIndex != -1) {
            val existingItem = current[existingIndex]
            current[existingIndex] = existingItem.copy(quantity = existingItem.quantity + item.quantity)
        } else {
            current.add(item)
        }
        _cartItems.value = current
    }

    fun checkout(onSuccess: () -> Unit) {
        if (_cartItems.value.isNotEmpty()) {
            lastOrderItems = _cartItems.value
            lastOrderTotal = _cartItems.value.sumOf { it.product.price * it.quantity }
            _cartItems.value = emptyList()
            onSuccess()
        }
    }
}
