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

    override suspend fun validateAndCalculateDiscount(
        code: String,
        subTotal: Double
    ): Result<PromotionDiscountResult> {
        val normalizedCode = code.trim().uppercase()
        if (normalizedCode.isEmpty()) {
            return Result.success(
                PromotionDiscountResult(
                    promotionCode = "",
                    discountAmount = 0.0,
                    isValid = false,
                    errorMessage = "Vui lòng nhập mã khuyến mãi"
                )
            )
        }
        if (subTotal < 0.0) {
            return Result.success(
                PromotionDiscountResult(
                    promotionCode = normalizedCode,
                    discountAmount = 0.0,
                    isValid = false,
                    errorMessage = "Giá trị đơn hàng không hợp lệ"
                )
            )
        }

        return try {
            val snapshot = promotionsCollection
                .whereEqualTo("code", normalizedCode)
                .whereEqualTo("isActive", true)
                .limit(1)
                .get()
                .await()

            if (snapshot.isEmpty) {
                return Result.success(
                    PromotionDiscountResult(
                        promotionCode = normalizedCode,
                        discountAmount = 0.0,
                        isValid = false,
                        errorMessage = "Mã khuyến mãi không tồn tại hoặc đã ngừng hoạt động"
                    )
                )
            }

            val promotion = snapshot.documents.first().toObject(Promotion::class.java)
                ?: return Result.success(
                    PromotionDiscountResult(
                        promotionCode = normalizedCode,
                        discountAmount = 0.0,
                        isValid = false,
                        errorMessage = "Dữ liệu mã khuyến mãi không hợp lệ"
                    )
                )

            val currentTime = System.currentTimeMillis()
            if (currentTime < promotion.startDate || currentTime > promotion.endDate) {
                return Result.success(
                    PromotionDiscountResult(
                        promotionCode = promotion.code,
                        discountAmount = 0.0,
                        isValid = false,
                        errorMessage = "Mã khuyến mãi chưa đến hạn hoặc đã quá hạn sử dụng"
                    )
                )
            }

            if (subTotal < promotion.minOrderValue) {
                return Result.success(
                    PromotionDiscountResult(
                        promotionCode = promotion.code,
                        discountAmount = 0.0,
                        isValid = false,
                        errorMessage = "Đơn hàng chưa đạt giá trị tối thiểu"
                    )
                )
            }

            val rawDiscount = when (promotion.discountType.trim().uppercase()) {
                "PERCENT" -> {
                    val percent = promotion.discountValue.coerceIn(0.0, 100.0)
                    val calc = subTotal * (percent / 100.0)
                    val max = promotion.maxDiscountAmount
                    if (max != null && max >= 0.0 && calc > max) max else calc
                }
                "FIXED" -> promotion.discountValue.coerceAtLeast(0.0)
                else -> {
                    return Result.success(
                        PromotionDiscountResult(
                            promotionCode = promotion.code,
                            discountAmount = 0.0,
                            isValid = false,
                            errorMessage = "Loại khuyến mãi không hợp lệ"
                        )
                    )
                }
            }

            val finalDiscount = rawDiscount.coerceIn(0.0, subTotal)

            Result.success(
                PromotionDiscountResult(
                    promotionCode = promotion.code,
                    discountAmount = finalDiscount,
                    isValid = true,
                    errorMessage = null
                )
            )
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
                    val promotions = snapshot.documents
                        .mapNotNull { it.toObject(Promotion::class.java) }
                        .sortedBy { it.code }
                    trySend(promotions)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun savePromotion(promotion: Promotion): Result<Unit> {
        val normalizedCode = promotion.code.trim().uppercase()
        val normalizedTitle = promotion.title.trim()
        val normalizedType = promotion.discountType.trim().uppercase()

        if (normalizedCode.isEmpty()) {
            return Result.failure(IllegalArgumentException("Mã khuyến mãi không được để trống"))
        }
        if (normalizedTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Tên khuyến mãi không được để trống"))
        }
        if (normalizedType != "PERCENT" && normalizedType != "FIXED") {
            return Result.failure(IllegalArgumentException("Loại khuyến mãi phải là PERCENT hoặc FIXED"))
        }
        if (promotion.discountValue < 0.0 || (normalizedType == "PERCENT" && promotion.discountValue > 100.0)) {
            return Result.failure(IllegalArgumentException("Giá trị giảm giá không hợp lệ"))
        }
        if (promotion.minOrderValue < 0.0) {
            return Result.failure(IllegalArgumentException("Giá trị đơn tối thiểu không được âm"))
        }
        if (promotion.maxDiscountAmount != null && promotion.maxDiscountAmount < 0.0) {
            return Result.failure(IllegalArgumentException("Mức giảm tối đa không được âm"))
        }
        if (promotion.startDate <= 0L || promotion.endDate < promotion.startDate) {
            return Result.failure(IllegalArgumentException("Thời gian áp dụng không hợp lệ"))
        }

        return try {
            val docRef = if (promotion.promotionId.isBlank()) {
                promotionsCollection.document()
            } else {
                promotionsCollection.document(promotion.promotionId)
            }
            val promoToSave = promotion.copy(
                promotionId = docRef.id,
                code = normalizedCode,
                title = normalizedTitle,
                discountType = normalizedType
            )
            docRef.set(promoToSave).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setPromotionActive(promotionId: String, isActive: Boolean): Result<Unit> {
        if (promotionId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã định danh khuyến mãi không hợp lệ"))
        }
        return try {
            promotionsCollection.document(promotionId)
                .update("isActive", isActive)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
