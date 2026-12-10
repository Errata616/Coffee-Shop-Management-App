package com.example.coffeeshopmanagementsystem.core.model

data class Ingredient(
    val ingredientId: String = "",
    val name: String = "",
    val unit: String = "",
    val stockQuantity: Double = 0.0,
    val minThreshold: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
)
