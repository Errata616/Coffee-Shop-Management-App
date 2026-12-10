package com.example.coffeeshopmanagementsystem.core.model

import com.google.firebase.firestore.PropertyName

data class Promotion(
    val promotionId: String = "",
    val code: String = "",
    val title: String = "",
    val discountType: String = "PERCENT", // "PERCENT" | "FIXED"
    val discountValue: Double = 0.0,
    val minOrderValue: Double = 0.0,
    val maxDiscountAmount: Double? = null,
    val startDate: Long = 0L,
    val endDate: Long = 0L,

    @get:PropertyName("isActive")
    @set:PropertyName("isActive")
    var isActive: Boolean = true
)
