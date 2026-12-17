package com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

data class DailyRevenuePoint(
    val dayEpochMillis: Long = 0L,
    val totalRevenue: Double = 0.0,
    val orderCount: Int = 0
)

data class PaymentMethodSummary(
    val cashTotal: Double = 0.0,
    val qrTotal: Double = 0.0
)

data class BestSellingProduct(
    val productId: String = "",
    val productName: String = "",
    val totalQuantity: Int = 0,
    val totalRevenue: Double = 0.0
)

@Singleton
class AnalyticsRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val ordersCollection = firestore.collection("orders")
    private val orderItemsCollection = firestore.collection("order_items")

    private fun startOfLocalDayMillis(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(zoneId)
            .toLocalDate()
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    suspend fun getDailyRevenue(fromMillis: Long, toMillis: Long): Result<List<DailyRevenuePoint>> {
        if (fromMillis > toMillis) {
            return Result.failure(IllegalArgumentException("Khoảng thời gian không hợp lệ"))
        }
        return try {
            val snapshot = ordersCollection
                .whereEqualTo("status", "PAID")
                .get()
                .await()

            val zoneId = ZoneId.systemDefault()
            val grouped = snapshot.documents
                .mapNotNull { doc ->
                    val status = doc.getString("status") ?: return@mapNotNull null
                    if (status != "PAID") return@mapNotNull null
                    val paidAt = doc.getLong("paidAt") ?: doc.getLong("createdAt") ?: 0L
                    if (paidAt !in fromMillis..toMillis) return@mapNotNull null
                    val finalTotal = (doc.getDouble("finalTotal") ?: 0.0).coerceAtLeast(0.0)
                    val bucketDay = startOfLocalDayMillis(paidAt, zoneId)
                    bucketDay to finalTotal
                }
                .groupBy(
                    keySelector = { pair -> pair.first },
                    valueTransform = { pair -> pair.second }
                )
                .map { (day, amounts) ->
                    DailyRevenuePoint(
                        dayEpochMillis = day,
                        totalRevenue = amounts.sum(),
                        orderCount = amounts.size
                    )
                }
                .sortedBy { it.dayEpochMillis }

            Result.success(grouped)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCashVsQrSummary(fromMillis: Long, toMillis: Long): Result<PaymentMethodSummary> {
        if (fromMillis > toMillis) {
            return Result.failure(IllegalArgumentException("Khoảng thời gian không hợp lệ"))
        }
        return try {
            val snapshot = ordersCollection
                .whereEqualTo("status", "PAID")
                .get()
                .await()

            var cashTotal = 0.0
            var qrTotal = 0.0

            snapshot.documents.forEach { doc ->
                val status = doc.getString("status") ?: return@forEach
                if (status != "PAID") return@forEach
                val paidAt = doc.getLong("paidAt") ?: doc.getLong("createdAt") ?: 0L
                if (paidAt !in fromMillis..toMillis) return@forEach

                val finalTotal = (doc.getDouble("finalTotal") ?: 0.0).coerceAtLeast(0.0)
                when (doc.getString("paymentMethod")?.trim()?.uppercase()) {
                    "CASH" -> cashTotal += finalTotal
                    "VIETQR" -> qrTotal += finalTotal
                }
            }

            Result.success(
                PaymentMethodSummary(
                    cashTotal = cashTotal,
                    qrTotal = qrTotal
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTopSellingProducts(
        fromMillis: Long = 0L,
        toMillis: Long = Long.MAX_VALUE,
        limit: Int = 10
    ): Result<List<BestSellingProduct>> {
        if (fromMillis > toMillis) {
            return Result.failure(IllegalArgumentException("Khoảng thời gian không hợp lệ"))
        }
        return try {
            val paidOrdersSnapshot = ordersCollection
                .whereEqualTo("status", "PAID")
                .get()
                .await()

            val paidOrderIds = paidOrdersSnapshot.documents
                .mapNotNull { doc ->
                    val paidAt = doc.getLong("paidAt") ?: doc.getLong("createdAt") ?: 0L
                    if (paidAt !in fromMillis..toMillis) return@mapNotNull null
                    doc.getString("orderId")?.takeIf { it.isNotBlank() } ?: doc.id
                }
                .toHashSet()

            if (paidOrderIds.isEmpty()) {
                return Result.success(emptyList())
            }

            val itemsSnapshot = orderItemsCollection.get().await()

            val aggregated = itemsSnapshot.documents
                .mapNotNull { doc ->
                    val orderId = doc.getString("orderId") ?: return@mapNotNull null
                    if (orderId !in paidOrderIds) return@mapNotNull null

                    val prepStatus = doc.getString("prepStatus") ?: ""
                    if (prepStatus == "CANCELLED") return@mapNotNull null

                    val productId = doc.getString("productId").orEmpty().trim()
                    val productName = doc.getString("productName").orEmpty().trim()
                    val quantity = (doc.getLong("quantity") ?: 0L).toInt()
                    val unitPrice = (doc.getDouble("unitPrice") ?: 0.0).coerceAtLeast(0.0)
                    if (productName.isBlank() || quantity <= 0) return@mapNotNull null

                    val groupKey = productId.ifBlank { productName }
                    groupKey to BestSellingProduct(
                        productId = productId,
                        productName = productName,
                        totalQuantity = quantity,
                        totalRevenue = quantity * unitPrice
                    )
                }
                .groupBy(
                    keySelector = { it.first },
                    valueTransform = { it.second }
                )
                .map { (_, rows) ->
                    val first = rows.first()
                    BestSellingProduct(
                        productId = first.productId,
                        productName = first.productName,
                        totalQuantity = rows.sumOf { it.totalQuantity },
                        totalRevenue = rows.sumOf { it.totalRevenue }
                    )
                }
                .sortedWith(
                    compareByDescending<BestSellingProduct> { it.totalQuantity }
                        .thenByDescending { it.totalRevenue }
                )
                .take(limit.coerceAtLeast(1))

            Result.success(aggregated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
