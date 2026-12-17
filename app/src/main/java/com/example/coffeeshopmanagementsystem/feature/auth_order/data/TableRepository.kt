package com.example.coffeeshopmanagementsystem.feature.auth_order.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.model.Table
import com.example.coffeeshopmanagementsystem.core.utils.SeedData
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TableRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("tables")
    private val _tablesState = MutableStateFlow(SeedData.initialTables)

    fun observeTables(): Flow<List<Table>> = callbackFlow {
        trySend(_tablesState.value)

        val listener = collection.addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null && !snapshot.isEmpty) {
                val tables = snapshot.documents
                    .mapNotNull { it.toObject(Table::class.java) }
                    .sortedBy { it.name }
                if (tables.isNotEmpty()) {
                    _tablesState.value = tables
                    trySend(tables)
                }
            } else {
                trySend(_tablesState.value)
            }
        }
        awaitClose { listener.remove() }
    }

    suspend fun saveTable(table: Table): Result<String> = runCatching {
        require(table.name.isNotBlank()) { "Tên bàn không được để trống" }
        val id = if (table.tableId.isBlank()) "table_${System.currentTimeMillis()}" else table.tableId
        val toSave = table.copy(tableId = id)

        val currentList = _tablesState.value.toMutableList()
        val index = currentList.indexOfFirst { it.tableId == id }
        if (index >= 0) {
            currentList[index] = toSave
        } else {
            currentList.add(toSave)
        }
        _tablesState.value = currentList.sortedBy { it.name }

        runCatching {
            collection.document(id).set(toSave).await()
        }
        id
    }

    suspend fun deleteTable(tableId: String): Result<Unit> = runCatching {
        require(tableId.isNotBlank()) { "Thiếu mã bàn" }
        _tablesState.value = _tablesState.value.filter { it.tableId != tableId }
        runCatching {
            collection.document(tableId).delete().await()
        }
    }

    suspend fun updateTableStatus(tableId: String, status: String, currentOrderId: String?): Result<Unit> = runCatching {
        require(tableId.isNotBlank()) { "Thiếu mã bàn" }
        _tablesState.value = _tablesState.value.map {
            if (it.tableId == tableId) it.copy(status = status, currentOrderId = currentOrderId) else it
        }
        runCatching {
            collection.document(tableId).update(
                mapOf(
                    "status" to status,
                    "currentOrderId" to currentOrderId
                )
            ).await()
        }
    }
}
