package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data

import com.example.coffeeshopmanagementsystem.core.domain.InventoryContract
import com.example.coffeeshopmanagementsystem.core.domain.PromotionContract
import com.example.coffeeshopmanagementsystem.core.model.PromotionDiscountResult
import com.example.coffeeshopmanagementsystem.core.domain.ShiftContract
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

data class PaymentRequest(
    val orderId: String,
    val actorId: String,
    val paymentMethod: String,
    val promotionCode: String? = null,
    val discountAmount: Double = 0.0
)

data class PaymentCompletionResult(
    val paidOrder: Order,
    val billedItems: List<OrderItem>,
    val postPaymentWarnings: List<String> = emptyList()
)

@Singleton
class PaymentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val inventoryContract: InventoryContract,
    private val promotionContract: PromotionContract,
    private val shiftContract: ShiftContract
) {

    fun observeOrder(orderId: String): Flow<Order?> = callbackFlow {
        val listener = firestore.collection(KitchenPaymentConstants.COLLECTION_ORDERS)
            .document(orderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val order = snapshot?.toObject(Order::class.java)?.let { parsed ->
                    if (parsed.orderId.isBlank()) parsed.copy(orderId = snapshot.id) else parsed
                }
                trySend(order)
            }

        awaitClose { listener.remove() }
    }

    fun observeOrderItems(orderId: String): Flow<List<OrderItem>> = callbackFlow {
        val listener = firestore.collection(KitchenPaymentConstants.COLLECTION_ORDER_ITEMS)
            .whereEqualTo("orderId", orderId)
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

    fun observeActivePromotions(): Flow<List<Promotion>> {
        return promotionContract.observeActivePromotions()
    }

    suspend fun validateAndCalculateDiscount(
        code: String,
        subTotal: Double
    ): Result<PromotionDiscountResult> {
        if (code.isBlank()) {
            return Result.failure(IllegalArgumentException("Vui lòng nhập mã giảm giá."))
        }
        if (subTotal < 0.0) {
            return Result.failure(IllegalArgumentException("Tổng tiền tạm tính không hợp lệ."))
        }
        return try {
            promotionContract.validateAndCalculateDiscount(code.trim(), subTotal)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Đánh dấu bàn sang PAYMENT_PENDING khi mở màn hình thanh toán cho đơn DINE_IN.
     * Tuân thủ Read-All-First trong Transaction.
     */
    suspend fun markTablePaymentPending(orderId: String): Result<Unit> {
        if (orderId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã đơn hàng không hợp lệ."))
        }

        return try {
            val orderRef = firestore
                .collection(KitchenPaymentConstants.COLLECTION_ORDERS)
                .document(orderId)

            firestore.runTransaction { transaction ->
                // 1. READ-ALL-FIRST
                val orderSnap = transaction.get(orderRef)
                val order = orderSnap.toObject(Order::class.java) ?: return@runTransaction
                if (order.status != KitchenPaymentConstants.ORDER_STATUS_OPEN) return@runTransaction
                if (order.orderType != KitchenPaymentConstants.ORDER_TYPE_DINE_IN) return@runTransaction

                val tableId = order.tableId?.takeIf { it.isNotBlank() } ?: return@runTransaction
                val tableRef = firestore
                    .collection(KitchenPaymentConstants.COLLECTION_TABLES)
                    .document(tableId)
                val tableSnap = transaction.get(tableRef)
                if (!tableSnap.exists()) return@runTransaction

                val currentTableStatus = tableSnap.getString("status")
                val tableCurrentOrderId = tableSnap.getString("currentOrderId")

                // 2. WRITE-ALL-AFTER
                if (tableCurrentOrderId == orderId &&
                    currentTableStatus == KitchenPaymentConstants.TABLE_STATUS_OCCUPIED
                ) {
                    transaction.update(
                        tableRef,
                        "status",
                        KitchenPaymentConstants.TABLE_STATUS_PAYMENT_PENDING
                    )
                }
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Khôi phục bàn từ PAYMENT_PENDING về OCCUPIED nếu thu ngân quay lại mà chưa thanh toán.
     */
    suspend fun revertTableToOccupiedIfPending(orderId: String): Result<Unit> {
        if (orderId.isBlank()) return Result.success(Unit)

        return try {
            val orderRef = firestore
                .collection(KitchenPaymentConstants.COLLECTION_ORDERS)
                .document(orderId)

            firestore.runTransaction { transaction ->
                // 1. READ-ALL-FIRST
                val orderSnap = transaction.get(orderRef)
                val order = orderSnap.toObject(Order::class.java) ?: return@runTransaction
                if (order.status != KitchenPaymentConstants.ORDER_STATUS_OPEN) return@runTransaction
                if (order.orderType != KitchenPaymentConstants.ORDER_TYPE_DINE_IN) return@runTransaction

                val tableId = order.tableId?.takeIf { it.isNotBlank() } ?: return@runTransaction
                val tableRef = firestore
                    .collection(KitchenPaymentConstants.COLLECTION_TABLES)
                    .document(tableId)
                val tableSnap = transaction.get(tableRef)
                if (!tableSnap.exists()) return@runTransaction

                val currentTableStatus = tableSnap.getString("status")
                val tableCurrentOrderId = tableSnap.getString("currentOrderId")

                // 2. WRITE-ALL-AFTER
                if (tableCurrentOrderId == orderId &&
                    currentTableStatus == KitchenPaymentConstants.TABLE_STATUS_PAYMENT_PENDING
                ) {
                    transaction.update(
                        tableRef,
                        "status",
                        KitchenPaymentConstants.TABLE_STATUS_OCCUPIED
                    )
                }
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Quy trình thanh toán chuẩn theo PROJECT_RULES.md (Người 2 - Khải):
     * 1. Transaction (Read-All-First): kiểm tra đơn còn OPEN, cập nhật đơn -> PAID,
     *    và đóng bàn về AVAILABLE (nếu DINE_IN).
     * 2. Sau khi transaction thành công: ghi nhận doanh thu vào ca qua ShiftContract.
     * 3. Cuối cùng: gọi trừ kho nguyên liệu qua InventoryContract (chỉ các món không bị CANCELLED).
     */
    suspend fun processPayment(request: PaymentRequest): Result<PaymentCompletionResult> {
        if (request.orderId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã đơn hàng không hợp lệ."))
        }
        if (request.paymentMethod != KitchenPaymentConstants.PAYMENT_METHOD_CASH &&
            request.paymentMethod != KitchenPaymentConstants.PAYMENT_METHOD_VIETQR
        ) {
            return Result.failure(IllegalArgumentException("Phương thức thanh toán không hợp lệ."))
        }
        if (request.discountAmount < 0.0) {
            return Result.failure(IllegalArgumentException("Số tiền giảm giá không được âm."))
        }

        return try {
            // Đọc danh sách món hợp lệ của đơn trước transaction để tính tổng chính xác và truyền trừ kho
            val allItems = getOrderItemsOnce(request.orderId).getOrThrow()
            val billedItems = allItems.filter { item ->
                item.prepStatus != KitchenPaymentConstants.PREP_STATUS_CANCELLED &&
                    item.quantity > 0 &&
                    item.unitPrice >= 0.0
            }
            if (billedItems.isEmpty()) {
                return Result.failure(
                    IllegalStateException("Đơn hàng không có món hợp lệ nào để thanh toán.")
                )
            }

            val computedSubTotal = billedItems.sumOf { it.unitPrice * it.quantity }
            val safeDiscount = request.discountAmount.coerceIn(0.0, computedSubTotal)
            val computedFinalTotal = max(0.0, computedSubTotal - safeDiscount)
            val normalizedPromoCode = request.promotionCode?.trim()?.takeIf { it.isNotBlank() }

            val activeShiftId = runCatching {
                if (request.actorId.isNotBlank()) shiftContract.getActiveShiftId(request.actorId) else null
            }.getOrNull()

            val paidAtMillis = System.currentTimeMillis()
            val orderRef = firestore
                .collection(KitchenPaymentConstants.COLLECTION_ORDERS)
                .document(request.orderId)

            val paidOrder = firestore.runTransaction { transaction ->
                // 1. READ-ALL-FIRST: đọc đơn hàng và (nếu DINE_IN) đọc luôn document bàn trước khi ghi
                val orderSnap = transaction.get(orderRef)
                val currentOrder = orderSnap.toObject(Order::class.java)
                    ?: throw IllegalStateException("Không tìm thấy đơn hàng.")

                val normalizedOrder = if (currentOrder.orderId.isBlank()) {
                    currentOrder.copy(orderId = orderSnap.id)
                } else {
                    currentOrder
                }

                if (normalizedOrder.status != KitchenPaymentConstants.ORDER_STATUS_OPEN) {
                    throw IllegalStateException("Đơn hàng này đã được thanh toán hoặc đã hủy.")
                }

                val tableId = if (normalizedOrder.orderType == KitchenPaymentConstants.ORDER_TYPE_DINE_IN) {
                    normalizedOrder.tableId?.takeIf { it.isNotBlank() }
                } else {
                    null
                }
                val tableRef = tableId?.let {
                    firestore.collection(KitchenPaymentConstants.COLLECTION_TABLES).document(it)
                }
                val tableSnap = tableRef?.let { transaction.get(it) }

                val effectiveShiftId = activeShiftId ?: normalizedOrder.shiftId

                // 2. WRITE-ALL-AFTER: cập nhật đơn sang PAID và giải phóng bàn về AVAILABLE
                transaction.update(
                    orderRef,
                    mapOf(
                        "status" to KitchenPaymentConstants.ORDER_STATUS_PAID,
                        "subTotal" to computedSubTotal,
                        "discountAmount" to safeDiscount,
                        "promotionCode" to normalizedPromoCode,
                        "finalTotal" to computedFinalTotal,
                        "paymentMethod" to request.paymentMethod,
                        "shiftId" to effectiveShiftId,
                        "paidAt" to paidAtMillis
                    )
                )

                if (tableRef != null && tableSnap != null && tableSnap.exists()) {
                    val currentTableOrderId = tableSnap.getString("currentOrderId")
                    if (currentTableOrderId == normalizedOrder.orderId || currentTableOrderId.isNullOrBlank()) {
                        transaction.update(
                            tableRef,
                            mapOf(
                                "status" to KitchenPaymentConstants.TABLE_STATUS_AVAILABLE,
                                "currentOrderId" to null
                            )
                        )
                    }
                }

                normalizedOrder.copy(
                    status = KitchenPaymentConstants.ORDER_STATUS_PAID,
                    subTotal = computedSubTotal,
                    discountAmount = safeDiscount,
                    promotionCode = normalizedPromoCode,
                    finalTotal = computedFinalTotal,
                    paymentMethod = request.paymentMethod,
                    shiftId = effectiveShiftId,
                    paidAt = paidAtMillis
                )
            }.await()

            val postPaymentWarnings = mutableListOf<String>()

            // Bước hậu thanh toán 1: Ghi nhận doanh thu vào ca làm việc qua ShiftContract
            val shiftIdToRecord = paidOrder.shiftId
            if (!shiftIdToRecord.isNullOrBlank()) {
                val shiftResult = runCatching {
                    shiftContract.recordPaymentToActiveShift(
                        shiftId = shiftIdToRecord,
                        amount = paidOrder.finalTotal,
                        paymentMethod = request.paymentMethod
                    )
                }.getOrElse { Result.failure(it) }

                if (shiftResult.isFailure) {
                    postPaymentWarnings.add(
                        "Đã thanh toán nhưng chưa cập nhật được doanh thu vào ca làm việc."
                    )
                }
            } else {
                postPaymentWarnings.add(
                    "Nhân viên chưa mở ca làm việc, doanh thu đơn này chưa gắn vào ca."
                )
            }

            // Bước hậu thanh toán 2: Trừ kho nguyên liệu qua InventoryContract
            val inventoryActorId = request.actorId.ifBlank { paidOrder.staffId }
            val stockResult = runCatching {
                inventoryContract.deductStockForOrder(
                    items = billedItems,
                    actorId = inventoryActorId
                )
            }.getOrElse { Result.failure(it) }

            if (stockResult.isFailure) {
                postPaymentWarnings.add(
                    "Đã thanh toán nhưng trừ kho tự động gặp sự cố: ${stockResult.exceptionOrNull()?.localizedMessage ?: "Lỗi không xác định"}."
                )
            }

            Result.success(
                PaymentCompletionResult(
                    paidOrder = paidOrder,
                    billedItems = billedItems,
                    postPaymentWarnings = postPaymentWarnings
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lắng nghe real-time lịch sử đơn đã thanh toán (mới nhất lên đầu).
     * Sử dụng Composite Index: orders(status, paidAt).
     */
    fun observePaidOrders(): Flow<List<Order>> = callbackFlow {
        val listener = firestore.collection(KitchenPaymentConstants.COLLECTION_ORDERS)
            .whereEqualTo("status", KitchenPaymentConstants.ORDER_STATUS_PAID)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(Order::class.java)?.let { order ->
                            if (order.orderId.isBlank()) order.copy(orderId = doc.id) else order
                        }
                    }
                    ?.sortedByDescending { it.paidAt ?: it.createdAt }
                    ?: emptyList()
                trySend(orders)
            }

        awaitClose { listener.remove() }
    }

    suspend fun getOrderItemsOnce(orderId: String): Result<List<OrderItem>> {
        if (orderId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã đơn hàng không hợp lệ."))
        }
        return try {
            val snapshot = firestore.collection(KitchenPaymentConstants.COLLECTION_ORDER_ITEMS)
                .whereEqualTo("orderId", orderId)
                .get()
                .await()

            val items = snapshot.documents
                .mapNotNull { doc ->
                    doc.toObject(OrderItem::class.java)?.let { item ->
                        if (item.itemId.isBlank()) item.copy(itemId = doc.id) else item
                    }
                }
                .sortedBy { it.createdAt }

            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
