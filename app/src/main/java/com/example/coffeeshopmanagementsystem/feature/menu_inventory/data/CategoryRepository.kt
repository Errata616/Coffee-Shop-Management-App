package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.model.Category
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeActiveCategories(): Flow<List<Category>>
    suspend fun saveCategory(category: Category): Result<String>
    suspend fun setCategoryActive(categoryId: String, isActive: Boolean): Result<Unit>
    suspend fun deleteCategory(categoryId: String): Result<Unit>
}

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CategoryRepository {

    private val collection = firestore.collection(FirestoreCollections.CATEGORIES)

    override fun observeCategories(): Flow<List<Category>> = callbackFlow {
        val listener = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { it.toObject(Category::class.java) }
                ?.sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })
                ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    override fun observeActiveCategories(): Flow<List<Category>> = callbackFlow {
        val listener = collection
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toObject(Category::class.java) }
                    ?.sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun saveCategory(category: Category): Result<String> = runCatching {
        val trimmedName = category.name.trim()
        require(trimmedName.isNotEmpty()) { "Tên danh mục không được để trống" }
        require(category.sortOrder >= 0) { "Thứ tự hiển thị phải >= 0" }

        val docRef = if (category.categoryId.isBlank()) {
            collection.document()
        } else {
            collection.document(category.categoryId)
        }

        val toSave = category.copy(
            categoryId = docRef.id,
            name = trimmedName
        )
        docRef.set(toSave).await()
        docRef.id
    }

    override suspend fun setCategoryActive(categoryId: String, isActive: Boolean): Result<Unit> = runCatching {
        require(categoryId.isNotBlank()) { "Thiếu mã danh mục" }
        collection.document(categoryId).update("isActive", isActive).await()
    }

    override suspend fun deleteCategory(categoryId: String): Result<Unit> = runCatching {
        require(categoryId.isNotBlank()) { "Thiếu mã danh mục" }
        val linkedProducts = firestore.collection(FirestoreCollections.PRODUCTS)
            .whereEqualTo("categoryId", categoryId)
            .whereEqualTo("isDeleted", false)
            .limit(1)
            .get()
            .await()

        require(linkedProducts.isEmpty) {
            "Không thể xóa danh mục đang có món. Hãy tắt hiển thị hoặc chuyển món sang danh mục khác."
        }
        collection.document(categoryId).delete().await()
    }
}
