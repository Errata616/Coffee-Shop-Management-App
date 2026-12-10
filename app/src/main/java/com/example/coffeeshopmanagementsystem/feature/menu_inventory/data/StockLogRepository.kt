package com.example.coffeeshopmanagementsystem.feature.menu_inventory.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.coffeeshopmanagementsystem.core.model.StockLog
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

interface StockLogRepository {
    fun observeStockLogs(ingredientId: String? = null): Flow<List<StockLog>>
}

@Singleton
class StockLogRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : StockLogRepository {

    private val collection = firestore.collection(FirestoreCollections.STOCK_LOGS)

    override fun observeStockLogs(ingredientId: String?): Flow<List<StockLog>> = callbackFlow {
        val query = if (ingredientId.isNullOrBlank()) {
            collection.orderBy("createdAt", Query.Direction.DESCENDING).limit(200)
        } else {
            collection.whereEqualTo("ingredientId", ingredientId)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { it.toObject(StockLog::class.java) }
                ?.sortedByDescending { it.createdAt }
                ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }
}
