package com.example.coffeeshopmanagementsystem.feature.shift_analytics.model

data class Shift(
    val shiftId: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val status: String = "OPEN",
    val openingCash: Double = 0.0,
    val totalCashSales: Double = 0.0,
    val totalQrSales: Double = 0.0,
    val expectedClosingCash: Double = 0.0,
    val actualClosingCash: Double? = null,
    val discrepancy: Double? = null,
    val openedAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null,
    val note: String = ""
)

data class Promotion(
    val promotionId: String = "",
    val code: String = "",
    val title: String = "",
    val discountType: String = "PERCENT", // PERCENT or FIXED
    val discountValue: Double = 0.0,
    val minOrderValue: Double = 0.0,
    val maxDiscountAmount: Double? = null,
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    @get:JvmName("getIsActive") @set:JvmName("setIsActive")
    var isActive: Boolean = true
)

data class PromotionDiscountResult(
    val isValid: Boolean = false,
    val discountAmount: Double = 0.0,
    val errorMessage: String? = null
)

data class Notification(
    val notificationId: String = "",
    val targetRole: String = "ALL", // ALL, ADMIN, STAFF, BARISTA
    val type: String = "ADMIN_NOTICE", // ORDER_READY, LOW_STOCK, ADMIN_NOTICE
    val title: String = "",
    val message: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Order(
    val orderId: String = "",
    val orderNumber: String = "",
    val orderType: String = "",
    val tableId: String? = null,
    val tableName: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val shiftId: String? = null,
    val status: String = "OPEN",
    val subTotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val promotionCode: String? = null,
    val finalTotal: Double = 0.0,
    val paymentMethod: String? = null, // CASH, VIETQR
    val createdAt: Long = System.currentTimeMillis(),
    val paidAt: Long? = null
)

data class OrderItem(
    val itemId: String = "",
    val orderId: String = "",
    val tableName: String = "",
    val productId: String = "",
    val productName: String = "",
    val sizeName: String = "",
    val toppings: List<String> = emptyList(),
    val note: String = "",
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val prepStatus: String = "PENDING",
    val cancelReason: String? = null,
    val cancelledBy: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
