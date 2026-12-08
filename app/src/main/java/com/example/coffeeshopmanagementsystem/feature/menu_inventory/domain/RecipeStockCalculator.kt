package com.team.cafepos.feature.menu_inventory.domain

import com.team.cafepos.core.model.Ingredient
import com.team.cafepos.core.model.OrderItem
import com.team.cafepos.core.model.Product

/**
 * Pure domain calculator for recipe aggregation, stock availability, and low-stock checks.
 * Per project schema, each product has one fixed recipe regardless of size or toppings.
 */
object RecipeStockCalculator {

    fun aggregateRequiredIngredients(
        items: List<OrderItem>,
        productsById: Map<String, Product>
    ): Map<String, Double> {
        val totals = linkedMapOf<String, Double>()
        for (item in items) {
            if (item.prepStatus == "CANCELLED" || item.quantity <= 0) continue
            val product = productsById[item.productId] ?: continue
            for (recipeItem in product.recipe) {
                if (recipeItem.ingredientId.isBlank() || recipeItem.quantityRequired <= 0.0) continue
                val requiredForItem = recipeItem.quantityRequired * item.quantity
                totals[recipeItem.ingredientId] = (totals[recipeItem.ingredientId] ?: 0.0) + requiredForItem
            }
        }
        return totals
    }

    fun isProductAvailable(
        product: Product,
        ingredientsById: Map<String, Ingredient>
    ): Boolean {
        if (product.isDeleted) return false
        if (product.recipe.isEmpty()) return product.isAvailable

        return product.recipe.all { recipeItem ->
            val ingredient = ingredientsById[recipeItem.ingredientId] ?: return@all false
            if (recipeItem.quantityRequired <= 0.0) {
                ingredient.stockQuantity > 0.0
            } else {
                ingredient.stockQuantity >= recipeItem.quantityRequired
            }
        }
    }

    fun shouldTriggerLowStockAlert(
        previousQuantity: Double,
        newQuantity: Double,
        minThreshold: Double
    ): Boolean {
        if (minThreshold < 0.0) return false
        return previousQuantity > minThreshold && newQuantity <= minThreshold
    }

    fun isLowStock(ingredient: Ingredient): Boolean {
        return ingredient.stockQuantity <= ingredient.minThreshold
    }
}
