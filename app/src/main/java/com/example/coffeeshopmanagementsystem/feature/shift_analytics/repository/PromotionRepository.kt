package com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository

import com.example.coffeeshopmanagementsystem.core.domain.PromotionContract
import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.example.coffeeshopmanagementsystem.core.model.PromotionDiscountResult
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromotionRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : PromotionContract {

    private val promotionsCollection = firestore.collection("promotions")

    override suspend fun validateAndCalculateDiscount(code: String, subTotal: Double): Result<PromotionDiscountResult> {
        return try {
            val snapshot = promotionsCollection
                .whereEqualTo("code", code)
                .whereEqualTo("isActive", true)
                .limit(1)
                .get()
                .await()

            if (snapshot.isEmpty) {
                return Result.success(PromotionDiscountResult(promotionCode = code, isValid = false, errorMessage = "Mã khuyến mãi không tồn tại hoặc đã hết hạn"))
            }

            val promotion = snapshot.documents.first().toObject(Promotion::class.java)
                ?: return Result.success(PromotionDiscountResult(promotionCode = code, isValid = false, errorMessage = "Dữ liệu mã không hợp lệ"))

            val currentTime = System.currentTimeMillis()
            if (currentTime < promotion.startDate || currentTime > promotion.endDate) {
                return Result.success(PromotionDiscountResult(promotionCode = code, isValid = false, errorMessage = "Mã khuyến mãi chưa đến hạn hoặc đã quá hạn sử dụng"))
            }

            if (subTotal < promotion.minOrderValue) {
                return Result.success(PromotionDiscountResult(promotionCode = code, isValid = false, errorMessage = "Đơn hàng chưa đạt giá trị tối thiểu"))
            }

            val discountAmount = if (promotion.discountType == "PERCENT") {
                val calc = subTotal * (promotion.discountValue / 100.0)
                val max = promotion.maxDiscountAmount
                if (max != null && calc > max) {
                    max
                } else {
                    calc
                }
            } else {
                promotion.discountValue
            }

            Result.success(PromotionDiscountResult(promotionCode = promotion.code, discountAmount = discountAmount, isValid = true))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeActivePromotions(): Flow<List<Promotion>> = callbackFlow {
        val listener = promotionsCollection
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val promotions = snapshot.documents.mapNotNull { it.toObject(Promotion::class.java) }
                    trySend(promotions)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun savePromotion(promotion: Promotion): Result<Unit> {
        return try {
            val docRef = if (promotion.promotionId.isEmpty()) {
                promotionsCollection.document()
            } else {
                promotionsCollection.document(promotion.promotionId)
            }
            val promoToSave = promotion.copy(promotionId = docRef.id)
            docRef.set(promoToSave).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
