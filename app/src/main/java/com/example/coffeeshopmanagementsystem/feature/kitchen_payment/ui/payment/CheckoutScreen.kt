package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.pdf.InvoicePdfPreviewDialog
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.KitchenPaymentFormatters
import java.io.File
import kotlin.math.ceil

@Composable
fun CheckoutRoute(
    orderId: String,
    currentStaffId: String,
    onNavigateBack: () -> Unit,
    onPaymentFinished: () -> Unit,
    onOpenPdfFile: ((File) -> Unit)? = null,
    viewModel: CheckoutViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var previewPdfFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(orderId, currentStaffId) {
        viewModel.initialize(orderId = orderId, currentStaffId = currentStaffId)
    }

    LaunchedEffect(uiState.exportedPdfFile) {
        val file = uiState.exportedPdfFile ?: return@LaunchedEffect
        if (onOpenPdfFile != null) {
            onOpenPdfFile.invoke(file)
        } else {
            previewPdfFile = file
        }
        viewModel.onPdfHandled()
    }

    CheckoutScreen(
        uiState = uiState,
        onNavigateBack = { viewModel.onCancelAndExit(onNavigateBack) },
        onPromotionCodeChanged = viewModel::onPromotionCodeChanged,
        onSelectPromotionSuggestion = viewModel::onSelectPromotionSuggestion,
        onApplyPromotion = viewModel::onApplyPromotion,
        onClearPromotion = viewModel::onClearPromotion,
        onSelectPaymentMethod = viewModel::onSelectPaymentMethod,
        onCashReceivedChanged = viewModel::onCashReceivedChanged,
        onQuickCashSelected = viewModel::onQuickCashSelected,
        onConfirmPayment = viewModel::onConfirmPayment,
        onExportPdf = viewModel::onExportPaidInvoicePdf,
        onFinishAfterPayment = onPaymentFinished,
        onDismissError = viewModel::onDismissError,
        onDismissInfo = viewModel::onDismissInfo
    )

    previewPdfFile?.let { file ->
        InvoicePdfPreviewDialog(
            pdfFile = file,
            onDismiss = { previewPdfFile = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    uiState: CheckoutUiState,
    onNavigateBack: () -> Unit,
    onPromotionCodeChanged: (String) -> Unit,
    onSelectPromotionSuggestion: (Promotion) -> Unit,
    onApplyPromotion: () -> Unit,
    onClearPromotion: () -> Unit,
    onSelectPaymentMethod: (String) -> Unit,
    onCashReceivedChanged: (String) -> Unit,
    onQuickCashSelected: (Long) -> Unit,
    onConfirmPayment: () -> Unit,
    onExportPdf: () -> Unit,
    onFinishAfterPayment: () -> Unit,
    onDismissError: () -> Unit,
    onDismissInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onDismissError()
    }

    LaunchedEffect(uiState.infoMessage) {
        val message = uiState.infoMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onDismissInfo()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Thanh toán đơn hàng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        uiState.order?.let { order ->
                            Text(
                                text = "${order.orderNumber} • ${order.tableName.ifBlank { "Mang đi" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (uiState.order != null && uiState.paidOrderResult == null) {
                Surface(
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tổng cần thu",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = KitchenPaymentFormatters.formatVnd(uiState.finalTotal),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onConfirmPayment,
                            enabled = uiState.canSubmitPayment,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (uiState.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Đang xử lý thanh toán...")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.selectedPaymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_VIETQR) {
                                        "Xác nhận đã nhận tiền VietQR"
                                    } else {
                                        "Xác nhận thanh toán tiền mặt"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.order == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không tìm thấy thông tin đơn hàng.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OrderSummaryCard(
                        order = uiState.order,
                        items = uiState.billedItems
                    )

                    PromotionSection(
                        codeInput = uiState.promotionCodeInput,
                        appliedCode = uiState.appliedPromotion?.promotionCode,
                        discountAmount = uiState.discountAmount,
                        activePromotions = uiState.activePromotions,
                        isApplying = uiState.isApplyingPromotion,
                        enabled = uiState.order.status == KitchenPaymentConstants.ORDER_STATUS_OPEN,
                        onCodeChanged = onPromotionCodeChanged,
                        onApply = onApplyPromotion,
                        onSelectSuggestion = onSelectPromotionSuggestion,
                        onClear = onClearPromotion
                    )

                    PaymentMethodSection(
                        selectedMethod = uiState.selectedPaymentMethod,
                        enabled = uiState.order.status == KitchenPaymentConstants.ORDER_STATUS_OPEN,
                        onSelectMethod = onSelectPaymentMethod
                    )

                    if (uiState.selectedPaymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_CASH) {
                        CashInputSection(
                            finalTotal = uiState.finalTotal,
                            cashReceivedInput = uiState.cashReceivedInput,
                            changeAmount = uiState.changeAmount,
                            onCashReceivedChanged = onCashReceivedChanged,
                            onQuickCashSelected = onQuickCashSelected
                        )
                    } else {
                        VietQrSection(
                            qrImageUrl = uiState.vietQrImageUrl,
                            amount = uiState.finalTotal,
                            orderCode = uiState.order.orderNumber.ifBlank { uiState.order.orderId },
                            accountConfig = uiState.vietQrConfig
                        )
                    }

                    PriceBreakdownCard(
                        subTotal = uiState.subTotal,
                        discountAmount = uiState.discountAmount,
                        promotionCode = uiState.appliedPromotion?.promotionCode,
                        finalTotal = uiState.finalTotal
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Hộp thoại kết quả sau khi thanh toán thành công
    val paidOrder = uiState.paidOrderResult
    if (paidOrder != null) {
        PaymentSuccessDialog(
            order = paidOrder,
            warnings = uiState.postPaymentWarnings,
            isExportingPdf = uiState.isExportingPdf,
            onExportPdf = onExportPdf,
            onFinish = onFinishAfterPayment
        )
    }
}

@Composable
private fun OrderSummaryCard(
    order: Order,
    items: List<OrderItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Chi tiết hóa đơn (${items.sumOf { it.quantity }} món)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = KitchenPaymentFormatters.orderTypeLabel(order.orderType),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            if (items.isEmpty()) {
                Text(
                    text = "Đơn hàng chưa có món nào.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val title = buildString {
                                append(item.productName)
                                if (item.sizeName.isNotBlank()) append(" (${item.sizeName})")
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (item.toppings.isNotEmpty()) {
                                Text(
                                    text = "+ ${item.toppings.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (item.note.isNotBlank()) {
                                Text(
                                    text = "Ghi chú: ${item.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${KitchenPaymentFormatters.formatVnd(item.unitPrice)} x ${item.quantity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = KitchenPaymentFormatters.formatVnd(item.unitPrice * item.quantity),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (index < items.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PromotionSection(
    codeInput: String,
    appliedCode: String?,
    discountAmount: Double,
    activePromotions: List<Promotion>,
    isApplying: Boolean,
    enabled: Boolean,
    onCodeChanged: (String) -> Unit,
    onApply: () -> Unit,
    onSelectSuggestion: (Promotion) -> Unit,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Mã giảm giá / Khuyến mãi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = onCodeChanged,
                    enabled = enabled && !isApplying,
                    singleLine = true,
                    label = { Text("Nhập mã voucher") },
                    modifier = Modifier.weight(1f),
                    trailingIcon = {
                        if (codeInput.isNotEmpty() && enabled) {
                            IconButton(onClick = onClear) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Xóa mã"
                                )
                            }
                        }
                    }
                )
                Button(
                    onClick = onApply,
                    enabled = enabled && !isApplying && codeInput.isNotBlank(),
                    modifier = Modifier.height(54.dp)
                ) {
                    if (isApplying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Áp dụng")
                    }
                }
            }

            if (appliedCode != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Đang áp dụng $appliedCode (${KitchenPaymentFormatters.formatSignedDiscountVnd(discountAmount)})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = onClear) {
                        Text("Gỡ mã")
                    }
                }
            }

            if (activePromotions.isNotEmpty() && enabled) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Khuyến mãi đang có:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activePromotions.forEach { promo ->
                        AssistChip(
                            onClick = { onSelectSuggestion(promo) },
                            label = {
                                Text("${promo.code} - ${promo.title}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodSection(
    selectedMethod: String,
    enabled: Boolean,
    onSelectMethod: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Phương thức thanh toán",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedMethod == KitchenPaymentConstants.PAYMENT_METHOD_CASH,
                    onClick = { if (enabled) onSelectMethod(KitchenPaymentConstants.PAYMENT_METHOD_CASH) },
                    label = { Text("Tiền mặt") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedMethod == KitchenPaymentConstants.PAYMENT_METHOD_VIETQR,
                    onClick = { if (enabled) onSelectMethod(KitchenPaymentConstants.PAYMENT_METHOD_VIETQR) },
                    label = { Text("VietQR") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CashInputSection(
    finalTotal: Double,
    cashReceivedInput: String,
    changeAmount: Double?,
    onCashReceivedChanged: (String) -> Unit,
    onQuickCashSelected: (Long) -> Unit
) {
    val exactAmount = ceil(finalTotal).toLong().coerceAtLeast(0L)
    val quickOptions = remember(exactAmount) {
        listOf(exactAmount, 50_000L, 100_000L, 200_000L, 500_000L)
            .filter { it >= exactAmount }
            .distinct()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Tính tiền mặt",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cashReceivedInput,
                onValueChange = onCashReceivedChanged,
                singleLine = true,
                label = { Text("Tiền khách đưa (VNĐ)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickOptions.forEach { amount ->
                    AssistChip(
                        onClick = { onQuickCashSelected(amount) },
                        label = {
                            Text(
                                if (amount == exactAmount) "Vừa đủ" else KitchenPaymentFormatters.formatVnd(amount.toDouble())
                            )
                        }
                    )
                }
            }

            if (changeAmount != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (changeAmount >= 0) "Tiền thối lại:" else "Còn thiếu:",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = KitchenPaymentFormatters.formatVnd(kotlin.math.abs(changeAmount)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (changeAmount >= 0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceBreakdownCard(
    subTotal: Double,
    discountAmount: Double,
    promotionCode: String?,
    finalTotal: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tạm tính", style = MaterialTheme.typography.bodyLarge)
                Text(
                    KitchenPaymentFormatters.formatVnd(subTotal),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val promoText = if (!promotionCode.isNullOrBlank()) "Giảm giá ($promotionCode)" else "Giảm giá"
                Text(promoText, style = MaterialTheme.typography.bodyLarge)
                Text(
                    KitchenPaymentFormatters.formatSignedDiscountVnd(discountAmount),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (discountAmount > 0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Tổng thanh toán",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    KitchenPaymentFormatters.formatVnd(finalTotal),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PaymentSuccessDialog(
    order: Order,
    warnings: List<String>,
    isExportingPdf: Boolean,
    onExportPdf: () -> Unit,
    onFinish: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onFinish,
        icon = {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(40.dp)
            )
        },
        title = {
            Text(
                text = "Thanh toán thành công",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mã đơn: ${order.orderNumber}")
                Text("Tổng tiền: ${KitchenPaymentFormatters.formatVnd(order.finalTotal)}")
                Text("Phương thức: ${KitchenPaymentFormatters.paymentMethodLabel(order.paymentMethod)}")

                if (warnings.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Lưu ý đồng bộ:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }
                            warnings.forEach { warning ->
                                Text(
                                    text = "• $warning",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onExportPdf,
                enabled = !isExportingPdf
            ) {
                if (isExportingPdf) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Đang tạo PDF...")
                } else {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Xuất hóa đơn PDF")
                }
            }
        },
        confirmButton = {
            Button(onClick = onFinish) {
                Text("Hoàn tất")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun CheckoutScreenPreview() {
    CoffeeShopManagementSystemTheme {
        CheckoutScreen(
            uiState = CheckoutUiState(
                isLoading = false,
                order = Order(
                    orderId = "ORD001",
                    orderNumber = "HD-001",
                    tableName = "Bàn 01",
                    subTotal = 60000.0,
                    finalTotal = 60000.0
                ),
                billedItems = listOf(
                    OrderItem(
                        itemId = "ITEM001",
                        orderId = "ORD001",
                        productName = "Cà phê sữa đá",
                        quantity = 2,
                        unitPrice = 30000.0
                    )
                ),
                subTotal = 60000.0
            ),
            onNavigateBack = {},
            onPromotionCodeChanged = {},
            onSelectPromotionSuggestion = {},
            onApplyPromotion = {},
            onClearPromotion = {},
            onSelectPaymentMethod = {},
            onCashReceivedChanged = {},
            onQuickCashSelected = {},
            onConfirmPayment = {},
            onExportPdf = {},
            onFinishAfterPayment = {},
            onDismissError = {},
            onDismissInfo = {}
        )
    }
}
