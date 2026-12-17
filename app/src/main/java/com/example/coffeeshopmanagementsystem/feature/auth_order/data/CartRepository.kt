package com.example.coffeeshopmanagementsystem.feature.auth_order.data

import com.example.coffeeshopmanagementsystem.core.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
    val selectedSize: String? = null,
    val selectedToppings: List<String> = emptyList(),
    val notes: String = ""
) {
    val key: String
        get() = product.productId.takeIf { it.isNotBlank() }
            ?: "${product.categoryId}:${product.name.trim().lowercase()}"

    val unitPrice: Double
        get() = product.basePrice

    val totalPrice: Double
        get() = unitPrice * quantity
}

@Singleton
class CartRepository @Inject constructor() {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addItem(product: Product) {
        val current = _cartItems.value.toMutableList()
        val productKey = product.productId.takeIf { it.isNotBlank() }
            ?: "${product.categoryId}:${product.name.trim().lowercase()}"
        val index = current.indexOfFirst { it.key == productKey }
        if (index >= 0) {
            val existing = current[index]
            current[index] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(CartItem(product = product, quantity = 1))
        }
        _cartItems.value = current
    }

    fun updateQuantity(itemKey: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItem(itemKey)
            return
        }
        _cartItems.value = _cartItems.value.map {
            if (it.key == itemKey) it.copy(quantity = newQuantity) else it
        }
    }

    fun removeItem(itemKey: String) {
        _cartItems.value = _cartItems.value.filter { it.key != itemKey }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }
}
