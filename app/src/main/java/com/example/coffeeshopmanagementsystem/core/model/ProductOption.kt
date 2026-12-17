package com.example.coffeeshopmanagementsystem.core.model

data class ProductOption(
    val optionId: String = "",
    val name: String = "",
    val extraPrice: Double = 0.0
)

typealias ProductSize = ProductOption
typealias Topping = ProductOption
