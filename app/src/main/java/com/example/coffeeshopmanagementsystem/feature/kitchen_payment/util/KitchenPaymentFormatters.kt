package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

internal object KitchenPaymentFormatters {

    private val vietnamLocale = Locale("vi", "VN")

    fun formatVnd(amount: Double): String {
        val safeAmount = max(0.0, amount).roundToLong()
        val formatter = NumberFormat.getNumberInstance(vietnamLocale)
        return "${formatter.format(safeAmount)} đ"
    }

    fun formatSignedDiscountVnd(discountAmount: Double): String {
        val safeAmount = max(0.0, discountAmount).roundToLong()
        if (safeAmount == 0L) return "0 đ"
        val formatter = NumberFormat.getNumberInstance(vietnamLocale)
        return "-${formatter.format(safeAmount)} đ"
    }

    fun formatTime(epochMillis: Long): String {
        if (epochMillis <= 0L) return "--:--"
        val sdf = SimpleDateFormat("HH:mm", vietnamLocale)
        return sdf.format(Date(epochMillis))
    }

    fun formatDateTime(epochMillis: Long): String {
        if (epochMillis <= 0L) return "--/--/---- --:--"
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", vietnamLocale)
        return sdf.format(Date(epochMillis))
    }

    fun formatElapsedMinutes(createdAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (createdAtMillis <= 0L) return "Vừa gọi"
        val diffMinutes = ((nowMillis - createdAtMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMinutes < 1L -> "Vừa gọi"
            diffMinutes < 60L -> "$diffMinutes phút trước"
            else -> {
                val hours = diffMinutes / 60L
                val remainMinutes = diffMinutes % 60L
                if (remainMinutes == 0L) "${hours} giờ trước" else "${hours}g ${remainMinutes}p trước"
            }
        }
    }

    fun elapsedMinutes(createdAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): Long {
        if (createdAtMillis <= 0L) return 0L
        return ((nowMillis - createdAtMillis) / 60_000L).coerceAtLeast(0L)
    }

    fun startOfTodayMillis(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    fun startOfDaysAgoMillis(daysAgo: Int): Long {
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -daysAgo)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    fun paymentMethodLabel(method: String?): String = when (method) {
        "CASH" -> "Tiền mặt"
        "VIETQR" -> "Chuyển khoản VietQR"
        else -> "Chưa thanh toán"
    }

    fun orderTypeLabel(orderType: String): String = when (orderType) {
        "DINE_IN" -> "Tại bàn"
        "TAKE_AWAY" -> "Mang đi"
        else -> orderType
    }
}
