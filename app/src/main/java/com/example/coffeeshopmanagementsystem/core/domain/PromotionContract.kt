package com.example.coffeeshopmanagementsystem.core.domain

import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.example.coffeeshopmanagementsystem.core.model.PromotionDiscountResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface PromotionContract {
    suspend fun validateAndCalculateDiscount(code: String, subTotal: Double): Result<PromotionDiscountResult>
    fun observeActivePromotions(): Flow<List<Promotion>>
}

class FakePromotionContract : PromotionContract {
    override suspend fun validateAndCalculateDiscount(code: String, subTotal: Double): Result<PromotionDiscountResult> {
        val upperCode = code.trim().uppercase()
        if (upperCode == "GIAM20" && subTotal >= 50000.0) {
            val discount = subTotal * 0.2
            return Result.success(PromotionDiscountResult(promotionCode = upperCode, discountAmount = discount))
        }

        else if (upperCode == "GIAM50K" && subTotal >= 100000.0) {
            return Result.success(PromotionDiscountResult(promotionCode = upperCode, discountAmount = 50000.0))
        }

        return Result.failure(Exception("Mã giảm giá không hợp lệ hoặc chưa đạt giá trị tối thiểu đơn hàng!"))
    }

    override fun observeActivePromotions(): Flow<List<Promotion>> {
        return flowOf(
            listOf(
                Promotion(
                    promotionId = "promo1",
                    code = "GIAM20",
                    title = "Giảm 20% cho đơn từ 50k",
                    discountType = "PERCENT",
                    discountValue = 20.0,
                    minOrderValue = 50000.0,
                    isActive = true
                ),
                Promotion(
                    promotionId = "promo2",
                    code = "GIAM50K",
                    title = "Giảm 50k cho đơn từ 100k",
                    discountType = "FIXED",
                    discountValue = 50000.0,
                    minOrderValue = 100000.0,
                    isActive = true
                )
            )
        )
    }
}
