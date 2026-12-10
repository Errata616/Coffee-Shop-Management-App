package com.example.coffeeshopmanagementsystem.core.utils

import java.text.DecimalFormat

object QuantityFormatter {
    private val format = DecimalFormat("#,##0.##")

    fun format(quantity: Double): String {
        return format.format(quantity)
    }
}
