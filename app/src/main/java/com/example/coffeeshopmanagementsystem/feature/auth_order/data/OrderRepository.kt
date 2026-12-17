package com.example.coffeeshopmanagementsystem.feature.auth_order.data

import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val ordersCollection = firestore.collection("orders")
    private val orderItemsCollection = firestore.collection("order_items")
    private val tablesCollection = firestore.collection("tables")

    suspend fun createOrder(order: Order, items: List<OrderItem>): Result<String> = runCatching {
        require(items.isNotEmpty()) { "Đơn hàng phải có ít nhất một món." }
        require(items.all { it.quantity > 0 && it.unitPrice >= 0.0 }) {
            "Số lượng hoặc giá món không hợp lệ."
        }

        val orderRef = if (order.orderId.isBlank()) ordersCollection.document() else ordersCollection.document(order.orderId)
        val finalOrderId = orderRef.id

        val subTotal = items.sumOf { it.unitPrice * it.quantity }
        val finalTotal = subTotal - order.discountAmount
        val tableRef = order.tableId
            ?.takeIf { it.isNotBlank() }
            ?.let { tablesCollection.document(it) }
        val tableExists = tableRef?.get()?.await()?.exists() == true

        val orderToSave = order.copy(
            orderId = finalOrderId,
            subTotal = subTotal,
            finalTotal = finalTotal.coerceAtLeast(0.0),
            createdAt = if (order.createdAt == 0L) System.currentTimeMillis() else order.createdAt
        )

        firestore.runBatch { batch ->
            batch.set(orderRef, orderToSave)

            items.forEach { item ->
                val itemRef = if (item.itemId.isBlank()) orderItemsCollection.document() else orderItemsCollection.document(item.itemId)
                val itemToSave = item.copy(
                    itemId = itemRef.id,
                    orderId = finalOrderId
                )
                batch.set(itemRef, itemToSave)
            }

            if (tableRef != null && tableExists) {
                batch.update(tableRef, mapOf(
                    "status" to "OCCUPIED",
                    "currentOrderId" to finalOrderId
                ))
            }
        }.await()

        finalOrderId
    }

    suspend fun getOrder(orderId: String): Result<Order?> = runCatching {
        val doc = ordersCollection.document(orderId).get().await()
        doc.toObject(Order::class.java)
    }

    fun observeOrderItems(orderId: String): Flow<List<OrderItem>> = callbackFlow {
        val listener = orderItemsCollection
            .whereEqualTo("orderId", orderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { it.toObject(OrderItem::class.java) } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateOrderItems(orderId: String, items: List<OrderItem>): Result<Unit> = runCatching {
        val existingSnapshot = orderItemsCollection.whereEqualTo("orderId", orderId).get().await()
        val orderDoc = ordersCollection.document(orderId).get().await()
        val order = orderDoc.toObject(Order::class.java) ?: throw Exception("Không tìm thấy đơn hàng")

        val subTotal = items.sumOf { it.unitPrice * it.quantity }
        val finalTotal = (subTotal - order.discountAmount).coerceAtLeast(0.0)

        firestore.runBatch { batch ->
            existingSnapshot.documents.forEach { doc ->
                batch.delete(doc.reference)
            }

            items.forEach { item ->
                val itemRef = orderItemsCollection.document()
                val itemToSave = item.copy(
                    itemId = itemRef.id,
                    orderId = orderId
                )
                batch.set(itemRef, itemToSave)
            }

            val orderRef = ordersCollection.document(orderId)
            batch.update(orderRef, mapOf(
                "subTotal" to subTotal,
                "finalTotal" to finalTotal
            ))
        }.await()
    }

    suspend fun cancelOrder(orderId: String, staffId: String): Result<Unit> = runCatching {
        val orderRef = ordersCollection.document(orderId)
        val orderDoc = orderRef.get().await()
        val order = orderDoc.toObject(Order::class.java) ?: throw Exception("Không tìm thấy đơn hàng")

        firestore.runBatch { batch ->
            batch.update(orderRef, mapOf(
                "status" to "CANCELLED"
            ))

            if (!order.tableId.isNullOrBlank()) {
                val tableRef = tablesCollection.document(order.tableId)
                batch.update(tableRef, mapOf(
                    "status" to "AVAILABLE",
                    "currentOrderId" to null
                ))
            }
        }.await()
    }

    suspend fun getOpenOrderByTable(tableId: String): Result<Order?> = runCatching {
        val snapshot = ordersCollection
            .whereEqualTo("tableId", tableId)
            .whereEqualTo("status", "OPEN")
            .limit(1)
            .get()
            .await()
        if (!snapshot.isEmpty) {
            snapshot.documents.first().toObject(Order::class.java)
        } else null
    }
}
