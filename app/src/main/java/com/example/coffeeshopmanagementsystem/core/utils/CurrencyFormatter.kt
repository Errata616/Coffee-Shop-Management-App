package com.example.coffeeshopmanagementsystem.core.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    fun format(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        return formatter.format(amount)
    }

    fun formatVnd(amount: Double): String {
        return format(amount)
    }
}
