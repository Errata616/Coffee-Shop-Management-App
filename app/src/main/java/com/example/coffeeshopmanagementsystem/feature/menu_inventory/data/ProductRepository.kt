package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.core.utils.SeedData
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.domain.RecipeStockCalculator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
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
    private val _productsState = MutableStateFlow(SeedData.initialProducts)

    override fun observeProducts(): Flow<List<Product>> = callbackFlow {
        trySend(_productsState.value.filter { !it.isDeleted })

        val listener = collection
            .whereEqualTo("isDeleted", false)
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.documents
                        .mapNotNull { doc ->
                            doc.toObject(Product::class.java)?.let { product ->
                                if (product.productId.isBlank()) product.copy(productId = doc.id) else product
                            }
                        }
                        .sortedBy { it.name.lowercase() }
                    if (list.isNotEmpty()) {
                        _productsState.value = list
                        trySend(list)
                    }
                } else {
                    trySend(_productsState.value.filter { !it.isDeleted })
                }
            }
        awaitClose { listener.remove() }
    }

    override fun observeAvailableProducts(): Flow<List<Product>> =
        observeProducts().map { list -> list.filter { it.isAvailable && !it.isDeleted } }

    override suspend fun getProductById(productId: String): Result<Product?> = runCatching {
        if (productId.isBlank()) return@runCatching null
        _productsState.value.firstOrNull { it.productId == productId }
            ?: runCatching { collection.document(productId).get().await().toObject(Product::class.java) }.getOrNull()
    }

    override suspend fun saveProduct(product: Product): Result<String> = runCatching {
        val trimmedName = product.name.trim()
        require(trimmedName.isNotEmpty()) { "Tên món không được để trống" }
        require(product.categoryId.isNotBlank()) { "Vui lòng chọn danh mục" }
        require(product.basePrice >= 0.0) { "Giá gốc không được âm" }

        val id = if (product.productId.isBlank()) "p_${System.currentTimeMillis()}" else product.productId

        val candidate = product.copy(
            productId = id,
            name = trimmedName,
            imageUrl = product.imageUrl.trim(),
            sizes = product.sizes.map { it.copy(name = it.name.trim()) },
            toppings = product.toppings.map { it.copy(name = it.name.trim()) },
            isDeleted = false
        )

        val currentList = _productsState.value.toMutableList()
        val index = currentList.indexOfFirst { it.productId == id }
        if (index >= 0) {
            currentList[index] = candidate
        } else {
            currentList.add(candidate)
        }
        _productsState.value = currentList.sortedBy { it.name.lowercase() }

        runCatching {
            collection.document(id).set(candidate).await()
        }
        id
    }

    override suspend fun setProductAvailable(productId: String, isAvailable: Boolean): Result<Unit> = runCatching {
        require(productId.isNotBlank()) { "Thiếu mã món" }
        _productsState.value = _productsState.value.map {
            if (it.productId == productId) it.copy(isAvailable = isAvailable) else it
        }
        runCatching {
            collection.document(productId).update("isAvailable", isAvailable).await()
        }
    }

    override suspend fun softDeleteProduct(productId: String): Result<Unit> = runCatching {
        require(productId.isNotBlank()) { "Thiếu mã món" }
        _productsState.value = _productsState.value.filter { it.productId != productId }
        runCatching {
            collection.document(productId).update(
                mapOf(
                    "isDeleted" to true,
                    "isAvailable" to false
                )
            ).await()
        }
    }
}
