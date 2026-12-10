package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.domain.NotificationContract
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.StockLog
import com.example.coffeeshopmanagementsystem.core.model.StockLogType
import com.example.coffeeshopmanagementsystem.core.utils.QuantityFormatter
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.domain.RecipeStockCalculator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface IngredientRepository {
    fun observeIngredients(): Flow<List<Ingredient>>
    suspend fun getIngredientById(ingredientId: String): Result<Ingredient?>
    suspend fun saveIngredient(ingredient: Ingredient, actorId: String): Result<String>
    suspend fun adjustStock(
        ingredientId: String,
        type: String,
        amount: Double,
        note: String,
        actorId: String
    ): Result<Unit>
}

@Singleton
class IngredientRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val notificationContract: NotificationContract,
    private val availabilitySyncer: ProductAvailabilitySyncer
) : IngredientRepository {

    private val ingredientCollection = firestore.collection(FirestoreCollections.INGREDIENTS)
    private val stockLogCollection = firestore.collection(FirestoreCollections.STOCK_LOGS)

    override fun observeIngredients(): Flow<List<Ingredient>> = callbackFlow {
        val listener = ingredientCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { it.toObject(Ingredient::class.java) }
                ?.sortedWith(
                    compareByDescending<Ingredient> { RecipeStockCalculator.isLowStock(it) }
                        .thenBy { it.name.lowercase() }
                )
                ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    override suspend fun getIngredientById(ingredientId: String): Result<Ingredient?> = runCatching {
        if (ingredientId.isBlank()) return@runCatching null
        ingredientCollection.document(ingredientId).get().await().toObject(Ingredient::class.java)
    }

    override suspend fun saveIngredient(ingredient: Ingredient, actorId: String): Result<String> = runCatching {
        val trimmedName = ingredient.name.trim()
        val trimmedUnit = ingredient.unit.trim()
        require(trimmedName.isNotEmpty()) { "Tên nguyên liệu không được để trống" }
        require(trimmedUnit.isNotEmpty()) { "Đơn vị tính không được để trống" }
        require(ingredient.stockQuantity >= 0.0) { "Số lượng tồn kho phải >= 0" }
        require(ingredient.minThreshold >= 0.0) { "Ngưỡng cảnh báo phải >= 0" }

        val isNew = ingredient.ingredientId.isBlank()
        val now = System.currentTimeMillis()
        val docRef = if (isNew) ingredientCollection.document() else ingredientCollection.document(ingredient.ingredientId)

        val toSave = ingredient.copy(
            ingredientId = docRef.id,
            name = trimmedName,
            unit = trimmedUnit,
            lastUpdated = now
        )

        if (isNew && toSave.stockQuantity > 0.0) {
            val logRef = stockLogCollection.document()
            val initialLog = StockLog(
                logId = logRef.id,
                ingredientId = toSave.ingredientId,
                ingredientName = toSave.name,
                changeAmount = toSave.stockQuantity,
                type = StockLogType.IMPORT,
                note = "Khởi tạo tồn kho ban đầu",
                actorId = actorId,
                createdAt = now
            )
            firestore.batch()
                .set(docRef, toSave)
                .set(logRef, initialLog)
                .commit()
                .await()
        } else {
            docRef.set(toSave).await()
        }

        if (RecipeStockCalculator.isLowStock(toSave)) {
            notificationContract.sendNotification(
                targetRole = "ADMIN",
                type = "LOW_STOCK",
                title = "Cảnh báo sắp hết nguyên liệu",
                message = "${toSave.name} còn ${QuantityFormatter.format(toSave.stockQuantity)} ${toSave.unit} (ngưỡng ${QuantityFormatter.format(toSave.minThreshold)} ${toSave.unit})."
            )
        }

        availabilitySyncer.syncAll()
        docRef.id
    }

    override suspend fun adjustStock(
        ingredientId: String,
        type: String,
        amount: Double,
        note: String,
        actorId: String
    ): Result<Unit> = runCatching {
        require(ingredientId.isNotBlank()) { "Thiếu mã nguyên liệu" }
        require(amount >= 0.0) { "Số lượng không được âm" }
        if (type == StockLogType.IMPORT || type == StockLogType.SPOILAGE) {
            require(amount > 0.0) { "Số lượng phải lớn hơn 0" }
        }
        require(type in setOf(StockLogType.IMPORT, StockLogType.MANUAL_ADJUST, StockLogType.SPOILAGE)) {
            "Loại điều chỉnh kho không hợp lệ"
        }

        val now = System.currentTimeMillis()
        val ingRef = ingredientCollection.document(ingredientId)
        val logRef = stockLogCollection.document()

        var previousQty = 0.0
        var newQty = 0.0
        var updatedIngredient: Ingredient? = null

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(ingRef)
            val current = snapshot.toObject(Ingredient::class.java)
                ?: throw IllegalStateException("Không tìm thấy nguyên liệu")

            previousQty = current.stockQuantity
            newQty = when (type) {
                StockLogType.IMPORT -> current.stockQuantity + amount
                StockLogType.SPOILAGE -> (current.stockQuantity - amount).coerceAtLeast(0.0)
                StockLogType.MANUAL_ADJUST -> amount
                else -> current.stockQuantity
            }
            val delta = newQty - current.stockQuantity

            val log = StockLog(
                logId = logRef.id,
                ingredientId = current.ingredientId,
                ingredientName = current.name,
                changeAmount = delta,
                type = type,
                note = note.trim().ifEmpty { defaultNoteForType(type) },
                actorId = actorId,
                createdAt = now
            )

            transaction.update(
                ingRef,
                mapOf(
                    "stockQuantity" to newQty,
                    "lastUpdated" to now
                )
            )
            transaction.set(logRef, log)
            updatedIngredient = current.copy(stockQuantity = newQty, lastUpdated = now)
        }.await()

        updatedIngredient?.let { ing ->
            if (RecipeStockCalculator.shouldTriggerLowStockAlert(previousQty, newQty, ing.minThreshold)) {
                notificationContract.sendNotification(
                    targetRole = "ADMIN",
                    type = "LOW_STOCK",
                    title = "Nguyên liệu sắp hết",
                    message = "${ing.name} chỉ còn ${QuantityFormatter.format(ing.stockQuantity)} ${ing.unit}."
                )
            }
        }

        availabilitySyncer.syncAll()
        Unit
    }

    private fun defaultNoteForType(type: String): String = when (type) {
        StockLogType.IMPORT -> "Nhập kho"
        StockLogType.SPOILAGE -> "Báo hư hỏng / hủy bỏ"
        StockLogType.MANUAL_ADJUST -> "Kiểm kê điều chỉnh tồn kho"
        else -> ""
    }
}
