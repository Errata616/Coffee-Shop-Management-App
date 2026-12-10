package com.example.coffeeshopmanagementsystem.core.model

data class Shift(
    val shiftId: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val status: String = "OPEN", // "OPEN" | "CLOSED"
    val openingCash: Double = 0.0,
    val totalCashSales: Double = 0.0,
    val totalQrSales: Double = 0.0,
    val expectedClosingCash: Double = 0.0,
    val actualClosingCash: Double? = null,
    val discrepancy: Double? = null,
    val openedAt: Long = 0L,
    val closedAt: Long? = null,
    val note: String = ""
)
