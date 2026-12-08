package com.team.cafepos.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.team.cafepos.core.model.Ingredient
import com.team.cafepos.core.model.Product
import com.team.cafepos.feature.menu_inventory.domain.RecipeStockCalculator
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductAvailabilitySyncer @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    /**
     * Recomputes `isAvailable` for all non-deleted products that define a recipe,
     * committing batch updates only for products whose availability actually changed.
     */
    suspend fun syncAll(): Result<Unit> = runCatching {
        val productsSnapshot = firestore.collection(FirestoreCollections.PRODUCTS)
            .whereEqualTo("isDeleted", false)
            .get()
            .await()

        val ingredientsSnapshot = firestore.collection(FirestoreCollections.INGREDIENTS)
            .get()
            .await()

        val ingredientsById = ingredientsSnapshot.documents
            .mapNotNull { it.toObject(Ingredient::class.java) }
            .associateBy { it.ingredientId }

        val products = productsSnapshot.documents
            .mapNotNull { it.toObject(Product::class.java) }

        val batch = firestore.batch()
        var hasUpdates = false

        for (product in products) {
            if (product.recipe.isEmpty()) continue
            val newAvailability = RecipeStockCalculator.isProductAvailable(product, ingredientsById)
            if (newAvailability != product.isAvailable) {
                val docRef = firestore.collection(FirestoreCollections.PRODUCTS).document(product.productId)
                batch.update(docRef, "isAvailable", newAvailability)
                hasUpdates = true
            }
        }

        if (hasUpdates) {
            batch.commit().await()
        }
    }
}
