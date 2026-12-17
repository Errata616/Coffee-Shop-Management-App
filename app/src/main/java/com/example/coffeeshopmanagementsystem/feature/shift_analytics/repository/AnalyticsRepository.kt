package com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository

import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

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

    suspend fun getDailyRevenue(fromMillis: Long, toMillis: Long): Result<List<com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.DailyRevenuePoint>> {
        return try {
            val snapshot = ordersCollection
                .whereEqualTo("status", "PAID")
                .get()
                .await()

            val dayMillis = 86_400_000L
            val grouped = snapshot.documents
                .mapNotNull { doc ->
                    val status = doc.getString("status") ?: return@mapNotNull null
                    if (status != "PAID") return@mapNotNull null
                    val paidAt = doc.getLong("paidAt") ?: doc.getLong("createdAt") ?: 0L
                    val finalTotal = doc.getDouble("finalTotal") ?: 0.0
                    if (paidAt !in fromMillis..toMillis) return@mapNotNull null
                    val bucketDay = (paidAt / dayMillis) * dayMillis
                    bucketDay to finalTotal
                }
                .groupBy(
                    keySelector = { pair -> pair.first },
                    valueTransform = { pair -> pair.second }
                )
                .map { (day, amounts) ->
                    _root_ide_package_.com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.DailyRevenuePoint(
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

    suspend fun getCashVsQrSummary(fromMillis: Long, toMillis: Long): Result<com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.PaymentMethodSummary> {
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

                val finalTotal = doc.getDouble("finalTotal") ?: 0.0
                when (doc.getString("paymentMethod")) {
                    "CASH" -> cashTotal += finalTotal
                    "VIETQR" -> qrTotal += finalTotal
                }
            }

            Result.success(
                _root_ide_package_.com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.PaymentMethodSummary(
                    cashTotal = cashTotal,
                    qrTotal = qrTotal
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTopSellingProducts(limit: Int = 10): Result<List<com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.BestSellingProduct>> {
        return try {
            val snapshot = orderItemsCollection.get().await()

            val aggregated = snapshot.documents
                .mapNotNull { doc ->
                    val prepStatus = doc.getString("prepStatus") ?: ""
                    if (prepStatus == "CANCELLED") return@mapNotNull null

                    val productId = doc.getString("productId") ?: ""
                    val productName = doc.getString("productName") ?: ""
                    val quantity = (doc.getLong("quantity") ?: 0L).toInt()
                    val unitPrice = doc.getDouble("unitPrice") ?: 0.0
                    if (productName.isBlank() || quantity <= 0) return@mapNotNull null

                    Triple(productId, productName, quantity) to (quantity * unitPrice)
                }
                .groupBy(
                    keySelector = { entry -> entry.first.second },
                    valueTransform = { entry -> entry }
                )
                .map { (name, rows) ->
                    val firstKey = rows.first().first
                    val totalQty = rows.sumOf { it.first.third }
                    val totalRev = rows.sumOf { it.second }
                    _root_ide_package_.com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.BestSellingProduct(
                        productId = firstKey.first,
                        productName = name,
                        totalQuantity = totalQty,
                        totalRevenue = totalRev
                    )
                }
                .sortedByDescending { it.totalQuantity }
                .take(limit)

            Result.success(aggregated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}