package com.example.coffeeshopmanagementsystem.core.domain

import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface MenuContract {
    fun observeActiveCategories(): Flow<List<Category>>
    fun observeAvailableProducts(): Flow<List<Product>>
}

class FakeMenuContract : MenuContract {
    override fun observeActiveCategories(): Flow<List<Category>> {
        return flowOf(
            listOf(
                Category("c1", "Coffee", 1, true),
                Category("c2", "Tea", 2, true),
                Category("c3", "Bakery", 3, true)
            )
        )
    }

    override fun observeAvailableProducts(): Flow<List<Product>> {
        return flowOf(
            listOf(
                Product(
                    productId = "p1",
                    name = "Cà phê sữa đá",
                    categoryId = "c1",
                    basePrice = 25000.0,
                    imageUrl = "",
                    isAvailable = true
                ),
                Product(
                    productId = "p2",
                    name = "Trà đào cam sả",
                    categoryId = "c2",
                    basePrice = 35000.0,
                    imageUrl = "",
                    isAvailable = true
                )
            )
        )
    }
}
