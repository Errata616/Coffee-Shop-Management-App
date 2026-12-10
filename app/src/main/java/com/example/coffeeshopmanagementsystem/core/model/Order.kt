package com.example.coffeeshopmanagementsystem.core.model

data class Order(
    val orderId: String = "",
    val orderNumber: String = "",
    val orderType: String = "DINE_IN", // "DINE_IN" | "TAKE_AWAY"
    val tableId: String? = null,
    val tableName: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val shiftId: String? = null,
    val status: String = "OPEN", // "OPEN" | "PAID" | "CANCELLED"
    val subTotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val promotionCode: String? = null,
    val finalTotal: Double = 0.0,
    val paymentMethod: String? = null, // "CASH" | "VIETQR"
    val createdAt: Long = 0L,
    val paidAt: Long? = null
)
