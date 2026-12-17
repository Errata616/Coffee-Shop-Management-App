package com.example.coffeeshopmanagementsystem.core.model

data class Table(
    val tableId: String = "",
    val name: String = "",
    val areaName: String = "",
    val capacity: Int = 4,
    val status: String = "AVAILABLE", // "AVAILABLE" | "OCCUPIED" | "PAYMENT_PENDING"
    val currentOrderId: String? = null
)
