package com.example.coffeeshopmanagementsystem.core.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val vietnamLocale = Locale("vi", "VN")
    private val currencyFormat = NumberFormat.getCurrencyInstance(vietnamLocale)

    fun formatVnd(amount: Double): String {
        return currencyFormat.format(amount)
    }
}
