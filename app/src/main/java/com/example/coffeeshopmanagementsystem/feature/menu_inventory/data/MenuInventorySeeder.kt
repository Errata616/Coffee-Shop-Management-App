package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.example.coffeeshopmanagementsystem.core.model.StockLog
import com.example.coffeeshopmanagementsystem.core.model.StockLogType
import com.example.coffeeshopmanagementsystem.core.utils.SeedData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenuInventorySeeder @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val availabilitySyncer: ProductAvailabilitySyncer
) {
    /**
     * Nạp dữ liệu mẫu Danh mục, Nguyên liệu, Thực đơn và Lịch sử nhập kho ban đầu lên Firestore
     * để kiểm thử đầy đủ các trường hợp tồn kho (bình thường, sắp hết, hết hàng, đồng bộ món).
     */
    suspend fun seedSampleMenuAndInventory(actorId: String): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val batch = firestore.batch()

        SeedData.initialCategories.forEach { category ->
            val ref = firestore.collection(FirestoreCollections.CATEGORIES).document(category.categoryId)
            batch.set(ref, category, SetOptions.merge())
        }

        SeedData.initialIngredients.forEach { ingredient ->
            val ref = firestore.collection(FirestoreCollections.INGREDIENTS).document(ingredient.ingredientId)
            val data = ingredient.copy(lastUpdated = now)
            batch.set(ref, data, SetOptions.merge())

            val logId = "seed_log_${ingredient.ingredientId}"
            val logRef = firestore.collection(FirestoreCollections.STOCK_LOGS).document(logId)
            val log = StockLog(
                logId = logId,
                ingredientId = ingredient.ingredientId,
                ingredientName = ingredient.name,
                changeAmount = ingredient.stockQuantity,
                type = StockLogType.IMPORT,
                note = "Dữ liệu mẫu khởi tạo kho",
                actorId = actorId,
                createdAt = now
            )
            batch.set(logRef, log, SetOptions.merge())
        }

        SeedData.initialProducts.forEach { product ->
            val ref = firestore.collection(FirestoreCollections.PRODUCTS).document(product.productId)
            batch.set(ref, product, SetOptions.merge())
        }

        batch.commit().await()
        availabilitySyncer.syncAll().getOrThrow()
    }
}
