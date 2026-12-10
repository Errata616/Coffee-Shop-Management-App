package com.example.coffeeshopmanagementsystem.core.model

data class OrderItem(
    val itemId: String = "",
    val orderId: String = "",
    val tableName: String = "",
    val productId: String = "",
    val productName: String = "",
    val sizeName: String = "",
    val toppings: List<String> = emptyList(),
    val note: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val prepStatus: String = "PENDING", // "PENDING" | "PREPARING" | "DONE" | "CANCELLED"
    val cancelReason: String? = null,
    val cancelledBy: String? = null,
    val createdAt: Long = 0L
)
