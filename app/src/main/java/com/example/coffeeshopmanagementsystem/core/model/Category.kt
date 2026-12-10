package com.example.coffeeshopmanagementsystem.core.model

data class Category(
    val categoryId: String = "",
    val name: String = "",
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)
