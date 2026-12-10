package com.example.coffeeshopmanagementsystem.core.model

data class StockLog(
    val logId: String = "",
    val ingredientId: String = "",
    val ingredientName: String = "",
    val changeAmount: Double = 0.0,
    val type: String = "",
    val note: String = "",
    val actorId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

object StockLogType {
    const val IMPORT = "IMPORT"
    const val SPOILAGE = "SPOILAGE"
    const val MANUAL_ADJUST = "MANUAL_ADJUST"
    const val ORDER_DEDUCT = "ORDER_DEDUCT"
}
