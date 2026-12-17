package com.example.coffeeshopmanagementsystem.core.model

data class PromotionDiscountResult(
    val promotionCode: String = "",
    val discountAmount: Double = 0.0,
    val isValid: Boolean = true,
    val errorMessage: String? = null
)
