package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.pdf

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.KitchenPaymentFormatters
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

/**
 * Tạo hóa đơn PDF bằng android.graphics.pdf.PdfDocument.
 * Bắt buộc chạy trên Dispatchers.IO theo PROJECT_RULES.md.
 */
@Singleton
class InvoicePdfGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val PAGE_WIDTH = 380 // Khổ hóa đơn gọn đẹp (tương đương ~134mm / A6)
        private const val MARGIN_HORIZONTAL = 20f
        private const val MARGIN_TOP = 24f
        private const val MARGIN_BOTTOM = 28f
        private const val MIN_PAGE_HEIGHT = 520
        private const val INVOICE_DIR_NAME = "invoices"
        private const val SHOP_NAME = "CAFE POS COFFEE SHOP"
        private const val SHOP_SUBTITLE = "HÓA ĐƠN THANH TOÁN"
    }

    suspend fun generateInvoicePdf(
        order: Order,
        items: List<OrderItem>
    ): Result<File> = withContext(Dispatchers.IO) {
        val billedItems = items.filter {
            it.prepStatus != KitchenPaymentConstants.PREP_STATUS_CANCELLED && it.quantity > 0
        }

        val pdfDocument = PdfDocument()
        try {
            val estimatedHeight = calculateRequiredPageHeight(billedItems, order)
            val pageInfo = PdfDocument.PageInfo.Builder(
                PAGE_WIDTH,
                max(MIN_PAGE_HEIGHT, estimatedHeight),
                1
            ).create()

            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val contentWidth = PAGE_WIDTH - MARGIN_HORIZONTAL * 2

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 10f
                typeface = Typeface.DEFAULT
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val smallMutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY
                textSize = 9f
                typeface = Typeface.DEFAULT
            }
            val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            var y = MARGIN_TOP
            val centerX = PAGE_WIDTH / 2f
            val rightX = PAGE_WIDTH - MARGIN_HORIZONTAL

            // 1. Tiêu đề quán
            canvas.drawText(SHOP_NAME, centerX, y, titlePaint)
            y += 18f
            canvas.drawText(SHOP_SUBTITLE, centerX, y, subtitlePaint)
            y += 14f
            canvas.drawLine(MARGIN_HORIZONTAL, y, rightX, y, dividerPaint)
            y += 18f

            // 2. Thông tin đơn hàng
            val orderCode = order.orderNumber.ifBlank { order.orderId }
            val timestampText = KitchenPaymentFormatters.formatDateTime(order.paidAt ?: order.createdAt)
            val tableDisplay = "${KitchenPaymentFormatters.orderTypeLabel(order.orderType)} - ${order.tableName.ifBlank { "Mang đi" }}"

            y = drawKeyValueRow(canvas, "Mã đơn:", orderCode, y, labelPaint, boldPaint)
            y = drawKeyValueRow(canvas, "Thời gian:", timestampText, y, labelPaint, labelPaint)
            y = drawKeyValueRow(canvas, "Phục vụ:", tableDisplay, y, labelPaint, labelPaint)
            y = drawKeyValueRow(canvas, "Thu ngân:", order.staffName.ifBlank { "Nhân viên" }, y, labelPaint, labelPaint)
            y = drawKeyValueRow(
                canvas,
                "Thanh toán:",
                KitchenPaymentFormatters.paymentMethodLabel(order.paymentMethod),
                y,
                labelPaint,
                boldPaint
            )

            y += 4f
            canvas.drawLine(MARGIN_HORIZONTAL, y, rightX, y, dividerPaint)
            y += 16f

            // 3. Header bảng món
            val colQtyX = PAGE_WIDTH - MARGIN_HORIZONTAL - 125f
            val colPriceRightX = rightX

            canvas.drawText("Món", MARGIN_HORIZONTAL, y, boldPaint)
            canvas.drawText("SL", colQtyX, y, boldPaint)
            boldPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Thành tiền", colPriceRightX, y, boldPaint)
            boldPaint.textAlign = Paint.Align.LEFT

            y += 8f
            canvas.drawLine(MARGIN_HORIZONTAL, y, rightX, y, dividerPaint)
            y += 15f

            // 4. Chi tiết từng món
            val nameMaxWidth = colQtyX - MARGIN_HORIZONTAL - 10f
            for (item in billedItems) {
                val itemTitle = buildString {
                    append(item.productName)
                    if (item.sizeName.isNotBlank()) {
                        append(" (${item.sizeName})")
                    }
                }
                val wrappedNameLines = wrapText(itemTitle, labelPaint, nameMaxWidth)
                val lineTotal = item.unitPrice * item.quantity

                wrappedNameLines.forEachIndexed { index, line ->
                    canvas.drawText(line, MARGIN_HORIZONTAL, y, labelPaint)
                    if (index == 0) {
                        canvas.drawText("x${item.quantity}", colQtyX, y, labelPaint)
                        labelPaint.textAlign = Paint.Align.RIGHT
                        canvas.drawText(
                            KitchenPaymentFormatters.formatVnd(lineTotal),
                            colPriceRightX,
                            y,
                            labelPaint
                        )
                        labelPaint.textAlign = Paint.Align.LEFT
                    }
                    y += 14f
                }

                if (item.toppings.isNotEmpty()) {
                    val toppingText = "+ Topping: ${item.toppings.joinToString(", ")}"
                    for (line in wrapText(toppingText, smallMutedPaint, contentWidth - 10f)) {
                        canvas.drawText(line, MARGIN_HORIZONTAL + 6f, y, smallMutedPaint)
                        y += 12f
                    }
                }

                if (item.note.isNotBlank()) {
                    val noteText = "* Ghi chú: ${item.note}"
                    for (line in wrapText(noteText, smallMutedPaint, contentWidth - 10f)) {
                        canvas.drawText(line, MARGIN_HORIZONTAL + 6f, y, smallMutedPaint)
                        y += 12f
                    }
                }

                y += 4f
            }

            canvas.drawLine(MARGIN_HORIZONTAL, y, rightX, y, dividerPaint)
            y += 18f

            // 5. Tổng hợp thanh toán
            y = drawKeyValueRow(
                canvas,
                "Tạm tính:",
                KitchenPaymentFormatters.formatVnd(order.subTotal),
                y,
                labelPaint,
                labelPaint
            )

            if (order.discountAmount > 0.0) {
                val promoLabel = order.promotionCode?.takeIf { it.isNotBlank() }
                    ?.let { "Giảm giá ($it):" }
                    ?: "Giảm giá:"
                y = drawKeyValueRow(
                    canvas,
                    promoLabel,
                    KitchenPaymentFormatters.formatSignedDiscountVnd(order.discountAmount),
                    y,
                    labelPaint,
                    labelPaint
                )
            }

            y += 6f
            y = drawKeyValueRow(
                canvas,
                "TỔNG CỘNG:",
                KitchenPaymentFormatters.formatVnd(order.finalTotal),
                y,
                totalPaint,
                totalPaint,
                rowSpacing = 22f
            )

            y += 4f
            canvas.drawLine(MARGIN_HORIZONTAL, y, rightX, y, dividerPaint)
            y += 20f

            // 6. Chân trang
            smallMutedPaint.textAlign = Paint.Align.CENTER
            canvas.drawText("Cảm ơn quý khách đã ủng hộ!", centerX, y, smallMutedPaint)
            y += 14f
            canvas.drawText("Hẹn gặp lại quý khách lần sau.", centerX, y, smallMutedPaint)

            pdfDocument.finishPage(page)

            // 7. Ghi file PDF vào thư mục cache/invoices
            val outputDir = File(context.cacheDir, INVOICE_DIR_NAME).apply {
                if (!exists()) mkdirs()
            }
            val safeFileName = orderCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val outputFile = File(outputDir, "HoaDon_${safeFileName}.pdf")

            FileOutputStream(outputFile).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }

            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            pdfDocument.close()
        }
    }

    private fun drawKeyValueRow(
        canvas: android.graphics.Canvas,
        key: String,
        value: String,
        y: Float,
        keyPaint: Paint,
        valuePaint: Paint,
        rowSpacing: Float = 16f
    ): Float {
        canvas.drawText(key, MARGIN_HORIZONTAL, y, keyPaint)
        val previousAlign = valuePaint.textAlign
        valuePaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(value, PAGE_WIDTH - MARGIN_HORIZONTAL, y, valuePaint)
        valuePaint.textAlign = previousAlign
        return y + rowSpacing
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return emptyList()
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var currentLine = ""

        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
            } else {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine)
                }
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }
        return lines
    }

    private fun calculateRequiredPageHeight(items: List<OrderItem>, order: Order): Int {
        var height = (MARGIN_TOP + MARGIN_BOTTOM).toInt()
        height += 180 // Header + thông tin đơn
        for (item in items) {
            height += 26
            if (item.toppings.isNotEmpty()) height += 20
            if (item.note.isNotBlank()) height += 20
        }
        height += 130 // Tổng cộng + footer
        if (order.discountAmount > 0.0) height += 18
        return height
    }
}
