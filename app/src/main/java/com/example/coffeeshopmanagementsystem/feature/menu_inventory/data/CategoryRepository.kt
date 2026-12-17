package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.utils.SeedData
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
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
    private val _categoriesState = MutableStateFlow(SeedData.initialCategories)

    override fun observeCategories(): Flow<List<Category>> = callbackFlow {
        trySend(_categoriesState.value)

        val listener = collection.addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null && !snapshot.isEmpty) {
                val list = snapshot.documents
                    .mapNotNull { it.toObject(Category::class.java) }
                    .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })
                if (list.isNotEmpty()) {
                    _categoriesState.value = list
                    trySend(list)
                }
            } else {
                trySend(_categoriesState.value)
            }
        }
        awaitClose { listener.remove() }
    }

    override fun observeActiveCategories(): Flow<List<Category>> =
        observeCategories().map { list -> list.filter { it.isActive } }

    override suspend fun saveCategory(category: Category): Result<String> = runCatching {
        val trimmedName = category.name.trim()
        require(trimmedName.isNotEmpty()) { "Tên danh mục không được để trống" }
        require(category.sortOrder >= 0) { "Thứ tự hiển thị phải >= 0" }

        val id = if (category.categoryId.isBlank()) "c_${System.currentTimeMillis()}" else category.categoryId
        val toSave = category.copy(
            categoryId = id,
            name = trimmedName
        )

        val currentList = _categoriesState.value.toMutableList()
        val index = currentList.indexOfFirst { it.categoryId == id }
        if (index >= 0) {
            currentList[index] = toSave
        } else {
            currentList.add(toSave)
        }
        _categoriesState.value = currentList.sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })

        runCatching {
            collection.document(id).set(toSave).await()
        }
        id
    }

    override suspend fun setCategoryActive(categoryId: String, isActive: Boolean): Result<Unit> = runCatching {
        require(categoryId.isNotBlank()) { "Thiếu mã danh mục" }
        _categoriesState.value = _categoriesState.value.map {
            if (it.categoryId == categoryId) it.copy(isActive = isActive) else it
        }
        runCatching {
            collection.document(categoryId).update("isActive", isActive).await()
        }
    }

    override suspend fun deleteCategory(categoryId: String): Result<Unit> = runCatching {
        require(categoryId.isNotBlank()) { "Thiếu mã danh mục" }
        _categoriesState.value = _categoriesState.value.filter { it.categoryId != categoryId }
        runCatching {
            collection.document(categoryId).delete().await()
        }
    }
}
