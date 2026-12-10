package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.domain.InventoryContract
import com.example.coffeeshopmanagementsystem.core.domain.NotificationContract
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.core.model.StockLog
import com.example.coffeeshopmanagementsystem.core.model.StockLogType
import com.example.coffeeshopmanagementsystem.core.utils.QuantityFormatter
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.domain.RecipeStockCalculator
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryContractImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val notificationContract: NotificationContract,
    private val availabilitySyncer: ProductAvailabilitySyncer
) : InventoryContract {

    override suspend fun deductStockForOrder(
        items: List<OrderItem>,
        actorId: String
    ): Result<Unit> = runCatching {
        val activeItems = items.filter { it.prepStatus != "CANCELLED" && it.quantity > 0 }
        if (activeItems.isEmpty()) return@runCatching

        val productIds = activeItems.map { it.productId }.filter { it.isNotBlank() }.distinct()
        if (productIds.isEmpty()) return@runCatching

        val productsById = mutableMapOf<String, Product>()
        for (productId in productIds) {
            val product = firestore.collection(FirestoreCollections.PRODUCTS)
                .document(productId)
                .get()
                .await()
                .toObject(Product::class.java)
            if (product != null) {
                productsById[productId] = product
            }
        }

        val requiredByIngredient = RecipeStockCalculator.aggregateRequiredIngredients(
            items = activeItems,
            productsById = productsById
        )
        if (requiredByIngredient.isEmpty()) return@runCatching

        val now = System.currentTimeMillis()
        val lowStockAlerts = mutableListOf<Ingredient>()
        val orderRefNote = activeItems.firstOrNull()?.orderId
            ?.takeIf { it.isNotBlank() }
            ?.let { "Trừ theo đơn $it" }
            ?: "Trừ theo đơn hàng"

        firestore.runTransaction { transaction ->
            val currentIngredients = mutableMapOf<String, Ingredient>()
            for (ingredientId in requiredByIngredient.keys) {
                val docRef = firestore.collection(FirestoreCollections.INGREDIENTS).document(ingredientId)
                val ingredient = transaction.get(docRef).toObject(Ingredient::class.java)
                if (ingredient != null) {
                    currentIngredients[ingredientId] = ingredient
                }
            }

            lowStockAlerts.clear()
            for ((ingredientId, requiredAmount) in requiredByIngredient) {
                val current = currentIngredients[ingredientId] ?: continue
                val newStock = (current.stockQuantity - requiredAmount).coerceAtLeast(0.0)
                val actualDelta = newStock - current.stockQuantity

                val ingRef = firestore.collection(FirestoreCollections.INGREDIENTS).document(ingredientId)
                transaction.update(
                    ingRef,
                    mapOf(
                        "stockQuantity" to newStock,
                        "lastUpdated" to now
                    )
                )

                val logRef = firestore.collection(FirestoreCollections.STOCK_LOGS).document()
                val log = StockLog(
                    logId = logRef.id,
                    ingredientId = current.ingredientId,
                    ingredientName = current.name,
                    changeAmount = actualDelta,
                    type = StockLogType.ORDER_DEDUCT,
                    note = orderRefNote,
                    actorId = actorId,
                    createdAt = now
                )
                transaction.set(logRef, log)

                if (RecipeStockCalculator.shouldTriggerLowStockAlert(
                        previousQuantity = current.stockQuantity,
                        newQuantity = newStock,
                        minThreshold = current.minThreshold
                    )
                ) {
                    lowStockAlerts.add(current.copy(stockQuantity = newStock, lastUpdated = now))
                }
            }
        }.await()

        for (alertIngredient in lowStockAlerts) {
            notificationContract.sendNotification(
                targetRole = "ADMIN",
                type = "LOW_STOCK",
                title = "Nguyên liệu sắp hết",
                message = "${alertIngredient.name} chỉ còn ${QuantityFormatter.format(alertIngredient.stockQuantity)} ${alertIngredient.unit}."
            )
        }

        availabilitySyncer.syncAll().getOrThrow()
    }

    override suspend fun syncProductAvailability(): Result<Unit> {
        return availabilitySyncer.syncAll()
    }
}
