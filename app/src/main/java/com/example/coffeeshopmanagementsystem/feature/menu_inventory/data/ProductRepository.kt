package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.domain.RecipeStockCalculator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface ProductRepository {
    fun observeProducts(): Flow<List<Product>>
    fun observeAvailableProducts(): Flow<List<Product>>
    suspend fun getProductById(productId: String): Result<Product?>
    suspend fun saveProduct(product: Product): Result<String>
    suspend fun setProductAvailable(productId: String, isAvailable: Boolean): Result<Unit>
    suspend fun softDeleteProduct(productId: String): Result<Unit>
}

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ProductRepository {

    private val collection = firestore.collection(FirestoreCollections.PRODUCTS)

    override fun observeProducts(): Flow<List<Product>> = callbackFlow {
        val listener = collection
            .whereEqualTo("isDeleted", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toObject(Product::class.java) }
                    ?.sortedBy { it.name.lowercase() }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override fun observeAvailableProducts(): Flow<List<Product>> = callbackFlow {
        val listener = collection
            .whereEqualTo("isDeleted", false)
            .whereEqualTo("isAvailable", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toObject(Product::class.java) }
                    ?.sortedBy { it.name.lowercase() }
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getProductById(productId: String): Result<Product?> = runCatching {
        if (productId.isBlank()) return@runCatching null
        collection.document(productId).get().await().toObject(Product::class.java)
    }

    override suspend fun saveProduct(product: Product): Result<String> = runCatching {
        val trimmedName = product.name.trim()
        require(trimmedName.isNotEmpty()) { "Tên món không được để trống" }
        require(product.categoryId.isNotBlank()) { "Vui lòng chọn danh mục" }
        require(product.basePrice >= 0.0) { "Giá gốc không được âm" }
        require(product.sizes.all { it.name.isNotBlank() && it.extraPrice >= 0.0 }) {
            "Size phải có tên và giá cộng thêm >= 0"
        }
        require(product.toppings.all { it.name.isNotBlank() && it.extraPrice >= 0.0 }) {
            "Topping phải có tên và giá cộng thêm >= 0"
        }
        require(product.recipe.all { it.ingredientId.isNotBlank() && it.quantityRequired > 0.0 }) {
            "Định lượng nguyên liệu trong công thức phải > 0"
        }

        val docRef = if (product.productId.isBlank()) {
            collection.document()
        } else {
            collection.document(product.productId)
        }

        val candidate = product.copy(
            productId = docRef.id,
            name = trimmedName,
            imageUrl = product.imageUrl.trim(),
            sizes = product.sizes.map { it.copy(name = it.name.trim()) },
            toppings = product.toppings.map { it.copy(name = it.name.trim()) },
            isDeleted = false
        )

        val computedAvailability = if (candidate.recipe.isNotEmpty()) {
            val ingredientsMap = firestore.collection(FirestoreCollections.INGREDIENTS)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Ingredient::class.java) }
                .associateBy { it.ingredientId }
            RecipeStockCalculator.isProductAvailable(candidate, ingredientsMap)
        } else {
            candidate.isAvailable
        }

        val toSave = candidate.copy(isAvailable = computedAvailability)
        docRef.set(toSave).await()
        docRef.id
    }

    override suspend fun setProductAvailable(productId: String, isAvailable: Boolean): Result<Unit> = runCatching {
        require(productId.isNotBlank()) { "Thiếu mã món" }
        collection.document(productId).update("isAvailable", isAvailable).await()
    }

    override suspend fun softDeleteProduct(productId: String): Result<Unit> = runCatching {
        require(productId.isNotBlank()) { "Thiếu mã món" }
        collection.document(productId).update(
            mapOf(
                "isDeleted" to true,
                "isAvailable" to false
            )
        ).await()
    }
}
