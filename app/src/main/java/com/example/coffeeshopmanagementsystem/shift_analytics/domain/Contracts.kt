package com.example.coffeeshopmanagementsystem.shift_analytics.domain

import com.example.coffeeshopmanagementsystem.shift_analytics.model.Promotion
import com.example.coffeeshopmanagementsystem.shift_analytics.model.PromotionDiscountResult
import kotlinx.coroutines.flow.Flow

interface ShiftContract {
    suspend fun getActiveShiftId(staffId: String): String?
    suspend fun recordPaymentToActiveShift(shiftId: String, amount: Double, paymentMethod: String): Result<Unit>
}

interface PromotionContract {
    suspend fun validateAndCalculateDiscount(code: String, subTotal: Double): Result<PromotionDiscountResult>
    fun observeActivePromotions(): Flow<List<Promotion>>
}

interface NotificationContract {
    suspend fun sendNotification(targetRole: String, type: String, title: String, message: String): Result<Unit>
}
