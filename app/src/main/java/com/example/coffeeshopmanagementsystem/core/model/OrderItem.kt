package com.example.coffeeshopmanagementsystem.core.model

data class OrderItem(
    val orderItemId: String = "",
    val orderId: String = "",
    val productId: String = "",
    val productName: String = "",
    val selectedSize: String = "",
    val selectedToppings: List<String> = emptyList(),
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val prepStatus: String = ""
)
