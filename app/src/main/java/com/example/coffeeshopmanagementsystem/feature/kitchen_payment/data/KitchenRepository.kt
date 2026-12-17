package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data

import com.example.coffeeshopmanagementsystem.core.domain.NotificationContract
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KitchenRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val notificationContract: NotificationContract
) {

    /**
     * Lắng nghe real-time toàn bộ món pha chế (PENDING, PREPARING, DONE) cho màn hình KDS.
     * Sắp xếp FIFO theo createdAt tăng dần để ưu tiên đơn gọi trước.
     */
    fun observeKitchenItems(): Flow<List<OrderItem>> = callbackFlow {
        val activeStatuses = listOf(
            KitchenPaymentConstants.PREP_STATUS_PENDING,
            KitchenPaymentConstants.PREP_STATUS_PREPARING,
            KitchenPaymentConstants.PREP_STATUS_DONE
        )

        val listener = firestore.collection(KitchenPaymentConstants.COLLECTION_ORDER_ITEMS)
            .whereIn("prepStatus", activeStatuses)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(OrderItem::class.java)?.let { item ->
                            if (item.itemId.isBlank()) item.copy(itemId = doc.id) else item
                        }
                    }
                    ?.sortedBy { it.createdAt }
                    ?: emptyList()
                trySend(items)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Lắng nghe real-time theo từng trạng thái cụ thể.
     * Sử dụng Composite Index: order_items(prepStatus, createdAt).
     */
    fun observeItemsByStatus(prepStatus: String): Flow<List<OrderItem>> = callbackFlow {
        val listener = firestore.collection(KitchenPaymentConstants.COLLECTION_ORDER_ITEMS)
            .whereEqualTo("prepStatus", prepStatus)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(OrderItem::class.java)?.let { item ->
                            if (item.itemId.isBlank()) item.copy(itemId = doc.id) else item
                        }
                    }
                    ?: emptyList()
                trySend(items)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Chuyển trạng thái pha chế theo luồng chuẩn: PENDING -> PREPARING -> DONE.
     * Dùng Firestore Transaction (Read-All-First) để tránh xung đột khi nhiều Barista bấm cùng lúc.
     * Khi món chuyển sang DONE sẽ tự động gửi thông báo ORDER_READY cho STAFF qua NotificationContract.
     */
    suspend fun updatePrepStatus(
        itemId: String,
        targetStatus: String
    ): Result<OrderItem> {
        if (itemId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã món không hợp lệ."))
        }
        if (targetStatus != KitchenPaymentConstants.PREP_STATUS_PREPARING &&
            targetStatus != KitchenPaymentConstants.PREP_STATUS_DONE &&
            targetStatus != KitchenPaymentConstants.PREP_STATUS_SERVED
        ) {
            return Result.failure(IllegalArgumentException("Trạng thái pha chế không hợp lệ."))
        }

        return try {
            val itemRef = firestore
                .collection(KitchenPaymentConstants.COLLECTION_ORDER_ITEMS)
                .document(itemId)

            val updatedItem = firestore.runTransaction { transaction ->
                // 1. READ-ALL-FIRST
                val snapshot = transaction.get(itemRef)
                val currentItem = snapshot.toObject(OrderItem::class.java)
                    ?: throw IllegalStateException("Không tìm thấy món cần cập nhật.")

                val normalizedItem = if (currentItem.itemId.isBlank()) {
                    currentItem.copy(itemId = snapshot.id)
                } else {
                    currentItem
                }

                validateTransition(
                    currentStatus = normalizedItem.prepStatus,
                    targetStatus = targetStatus
                )

                // 2. WRITE-ALL-AFTER
                transaction.update(itemRef, "prepStatus", targetStatus)

                normalizedItem.copy(prepStatus = targetStatus)
            }.await()

            if (targetStatus == KitchenPaymentConstants.PREP_STATUS_DONE) {
                notifyStaffOrderReady(updatedItem)
            }

            Result.success(updatedItem)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun validateTransition(currentStatus: String, targetStatus: String) {
        if (currentStatus == KitchenPaymentConstants.PREP_STATUS_CANCELLED) {
            throw IllegalStateException("Món này đã bị hủy, không thể cập nhật trạng thái pha chế.")
        }
        val isValid = when (targetStatus) {
            KitchenPaymentConstants.PREP_STATUS_PREPARING ->
                currentStatus == KitchenPaymentConstants.PREP_STATUS_PENDING
            KitchenPaymentConstants.PREP_STATUS_DONE ->
                currentStatus == KitchenPaymentConstants.PREP_STATUS_PREPARING || currentStatus == KitchenPaymentConstants.PREP_STATUS_PENDING
            KitchenPaymentConstants.PREP_STATUS_SERVED ->
                true // Staff can serve any prepared or ready item
            else -> false
        }
        if (!isValid) {
            throw IllegalStateException(
                "Không thể chuyển trạng thái từ $currentStatus sang $targetStatus."
            )
        }
    }

    private suspend fun notifyStaffOrderReady(doneItem: OrderItem) {
        val isFullOrderReady = runCatching {
            val orderItemsSnapshot = firestore
                .collection(KitchenPaymentConstants.COLLECTION_ORDER_ITEMS)
                .whereEqualTo("orderId", doneItem.orderId)
                .get()
                .await()

            val activeItems = orderItemsSnapshot.documents
                .mapNotNull { it.toObject(OrderItem::class.java) }
                .filter { it.prepStatus != KitchenPaymentConstants.PREP_STATUS_CANCELLED }

            activeItems.isNotEmpty() && activeItems.all {
                it.prepStatus == KitchenPaymentConstants.PREP_STATUS_DONE
            }
        }.getOrDefault(false)

        val tableLabel = doneItem.tableName.ifBlank { "Đơn hàng" }
        val title = if (isFullOrderReady) {
            "Đơn đã pha xong hoàn toàn"
        } else {
            "Món đã pha xong"
        }
        val message = if (isFullOrderReady) {
            "$tableLabel đã hoàn thành toàn bộ món, sẵn sàng phục vụ."
        } else {
            "$tableLabel: ${doneItem.productName} x${doneItem.quantity} đã pha xong."
        }

        // Lỗi gửi thông báo không làm hủy kết quả cập nhật trạng thái món đã commit
        runCatching {
            notificationContract.sendNotification(
                targetRole = KitchenPaymentConstants.ROLE_STAFF,
                type = KitchenPaymentConstants.NOTIFICATION_TYPE_ORDER_READY,
                title = title,
                message = message
            )
        }
    }
}
