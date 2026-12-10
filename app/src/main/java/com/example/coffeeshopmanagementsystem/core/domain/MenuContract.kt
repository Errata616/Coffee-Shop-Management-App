package com.example.coffeeshopmanagementsystem.core.domain

import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.model.Product
import kotlinx.coroutines.flow.Flow

interface MenuContract {
    fun observeActiveCategories(): Flow<List<Category>>
    fun observeAvailableProducts(): Flow<List<Product>>
}
