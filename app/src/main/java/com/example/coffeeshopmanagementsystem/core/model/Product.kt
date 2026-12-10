package com.example.coffeeshopmanagementsystem.core.model

data class Product(
    val productId: String = "",
    val name: String = "",
    val categoryId: String = "",
    val basePrice: Double = 0.0,
    val imageUrl: String = "",
    val sizes: List<ProductSize> = emptyList(),
    val toppings: List<Topping> = emptyList(),
    val recipe: List<RecipeItem> = emptyList(),
    val isAvailable: Boolean = true,
    val isDeleted: Boolean = false
)

data class ProductSize(
    val sizeId: String = "",
    val name: String = "",
    val extraPrice: Double = 0.0
)

data class Topping(
    val toppingId: String = "",
    val name: String = "",
    val extraPrice: Double = 0.0
)

data class RecipeItem(
    val ingredientId: String = "",
    val quantityRequired: Double = 0.0
)
