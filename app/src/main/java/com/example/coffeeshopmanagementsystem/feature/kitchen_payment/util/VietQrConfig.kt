package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.math.max
import kotlin.math.roundToLong

data class VietQrAccountConfig(
    val bankId: String = DEFAULT_BANK_ID,
    val bankDisplayName: String = DEFAULT_BANK_DISPLAY_NAME,
    val accountNo: String = DEFAULT_ACCOUNT_NO,
    val accountName: String = DEFAULT_ACCOUNT_NAME
) {
    companion object {
        // Cập nhật thông tin tài khoản thật của quán khi demo
        const val DEFAULT_BANK_ID = "MB"
        const val DEFAULT_BANK_DISPLAY_NAME = "MB Bank"
        const val DEFAULT_ACCOUNT_NO = "0987654321"
        const val DEFAULT_ACCOUNT_NAME = "CAFE POS COFFEE SHOP"
    }
}

object VietQrUrlBuilder {

    /**
     * Sinh URL VietQR động theo đúng quy chuẩn PROJECT_RULES.md:
     * https://img.vietqr.io/image/<BANK_ID>-<ACCOUNT_NO>-compact2.png?amount=<AMOUNT>&addInfo=<ORDER_CODE>
     */
    fun build(
        amount: Double,
        orderCode: String,
        config: VietQrAccountConfig = VietQrAccountConfig()
    ): String {
        val safeAmount = max(0.0, amount).roundToLong()
        val sanitizedCode = orderCode.trim().ifBlank { "CAFEPOS" }
        val encodedAddInfo = URLEncoder.encode(sanitizedCode, StandardCharsets.UTF_8.name())
        return "https://img.vietqr.io/image/${config.bankId}-${config.accountNo}-compact2.png" +
            "?amount=$safeAmount&addInfo=$encodedAddInfo"
    }
}
