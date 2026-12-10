package com.example.coffeeshopmanagementsystem.core.model

data class StockLog(
    val logId: String = "",
    val ingredientId: String = "",
    val ingredientName: String = "",
    val changeAmount: Double = 0.0,
    val type: String = "IMPORT", // "IMPORT" | "ORDER_DEDUCT" | "MANUAL_ADJUST" | "SPOILAGE"
    val note: String = "",
    val actorId: String = "",
    val createdAt: Long = 0L
)
