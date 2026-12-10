package com.example.coffeeshopmanagementsystem.core.model

import com.google.firebase.firestore.PropertyName

data class ProductOption(
    val name: String = "",
    val extraPrice: Double = 0.0
)

data class RecipeItem(
    val ingredientId: String = "",
    val ingredientName: String = "",
    val quantityRequired: Double = 0.0
)

data class Product(
    val productId: String = "",
    val name: String = "",
    val categoryId: String = "",
    val basePrice: Double = 0.0,
    val imageUrl: String = "",
    val sizes: List<ProductOption> = emptyList(),
    val toppings: List<ProductOption> = emptyList(),
    val recipe: List<RecipeItem> = emptyList(),

    @get:PropertyName("isAvailable")
    @set:PropertyName("isAvailable")
    var isAvailable: Boolean = true,

    @get:PropertyName("isDeleted")
    @set:PropertyName("isDeleted")
    var isDeleted: Boolean = false
)
