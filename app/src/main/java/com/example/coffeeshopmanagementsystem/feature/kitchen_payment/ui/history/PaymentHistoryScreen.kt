package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.pdf.InvoicePdfPreviewDialog
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.KitchenPaymentFormatters
import java.io.File

@Composable
fun PaymentHistoryRoute(
    onNavigateBack: (() -> Unit)? = null,
    onOpenPdfFile: ((File) -> Unit)? = null,
    viewModel: PaymentHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var previewPdfFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(uiState.exportedPdfFile) {
        val file = uiState.exportedPdfFile ?: return@LaunchedEffect
        if (onOpenPdfFile != null) {
            onOpenPdfFile.invoke(file)
        } else {
            previewPdfFile = file
        }
        viewModel.onPdfHandled()
    }

    PaymentHistoryScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onSelectDateFilter = viewModel::onSelectDateFilter,
        onSelectMethodFilter = viewModel::onSelectMethodFilter,
        onSelectOrder = viewModel::onSelectOrder,
        onDismissOrderDetail = viewModel::onDismissOrderDetail,
        onExportSelectedOrderPdf = viewModel::onExportSelectedOrderPdf,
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
fun PaymentHistoryScreen(
    uiState: PaymentHistoryUiState,
    onNavigateBack: (() -> Unit)? = null,
    onSearchQueryChanged: (String) -> Unit,
    onSelectDateFilter: (DateRangeFilter) -> Unit,
    onSelectMethodFilter: (PaymentMethodFilter) -> Unit,
    onSelectOrder: (Order) -> Unit,
    onDismissOrderDetail: () -> Unit,
    onExportSelectedOrderPdf: () -> Unit,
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
                    Text(
                        text = "Lịch sử thanh toán",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại"
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HistorySummaryBanner(
                orderCount = uiState.filteredOrders.size,
                totalRevenue = uiState.totalRevenue,
                cashRevenue = uiState.totalCashRevenue,
                qrRevenue = uiState.totalQrRevenue
            )

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                singleLine = true,
                placeholder = { Text("Tìm mã đơn, tên bàn, thu ngân...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Xóa tìm kiếm")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Bộ lọc thời gian
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateRangeFilter.entries.forEach { dateFilter ->
                    FilterChip(
                        selected = uiState.selectedDateFilter == dateFilter,
                        onClick = { onSelectDateFilter(dateFilter) },
                        label = { Text(dateFilter.label) }
                    )
                }
                PaymentMethodFilter.entries.forEach { methodFilter ->
                    FilterChip(
                        selected = uiState.selectedMethodFilter == methodFilter,
                        onClick = { onSelectMethodFilter(methodFilter) },
                        label = { Text(methodFilter.label) }
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.filteredOrders.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Không có hóa đơn thanh toán nào phù hợp.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.filteredOrders,
                            key = { it.orderId }
                        ) { order ->
                            PaidOrderCard(
                                order = order,
                                onClick = { onSelectOrder(order) }
                            )
                        }
                    }
                }
            }
        }
    }

    val selectedOrder = uiState.selectedOrder
    if (selectedOrder != null) {
        InvoiceDetailDialog(
            order = selectedOrder,
            items = uiState.selectedOrderItems,
            isLoadingItems = uiState.isLoadingOrderItems,
            isExportingPdf = uiState.isExportingPdf,
            onExportPdf = onExportSelectedOrderPdf,
            onDismiss = onDismissOrderDetail
        )
    }
}

@Composable
private fun HistorySummaryBanner(
    orderCount: Int,
    totalRevenue: Double,
    cashRevenue: Double,
    qrRevenue: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Doanh thu ($orderCount đơn)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = KitchenPaymentFormatters.formatVnd(totalRevenue),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tiền mặt: ${KitchenPaymentFormatters.formatVnd(cashRevenue)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "VietQR: ${KitchenPaymentFormatters.formatVnd(qrRevenue)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun PaidOrderCard(
    order: Order,
    onClick: () -> Unit
) {
    val isQr = order.paymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_VIETQR
    val badgeColor = if (isQr) Color(0xFF1565C0) else Color(0xFF2E7D32)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.orderNumber.ifBlank { order.orderId },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = badgeColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isQr) "VietQR" else "Tiền mặt",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${order.tableName.ifBlank { "Mang đi" }} • ${order.staffName.ifBlank { "Thu ngân" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = KitchenPaymentFormatters.formatVnd(order.finalTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = KitchenPaymentFormatters.formatDateTime(order.paidAt ?: order.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (order.discountAmount > 0.0) {
                    Text(
                        text = "Giảm ${KitchenPaymentFormatters.formatVnd(order.discountAmount)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
        }
    }
}

@Composable
private fun InvoiceDetailDialog(
    order: Order,
    items: List<OrderItem>,
    isLoadingItems: Boolean,
    isExportingPdf: Boolean,
    onExportPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Hóa đơn ${order.orderNumber.ifBlank { order.orderId }}",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = KitchenPaymentFormatters.formatDateTime(order.paidAt ?: order.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Bàn: ${order.tableName.ifBlank { "Mang đi" }} (${KitchenPaymentFormatters.orderTypeLabel(order.orderType)})")
                Text("Thu ngân: ${order.staffName.ifBlank { "Nhân viên" }}")
                Text("Phương thức: ${KitchenPaymentFormatters.paymentMethodLabel(order.paymentMethod)}")

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(4.dp))

                if (isLoadingItems) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                } else if (items.isEmpty()) {
                    Text(
                        text = "Không có chi tiết món.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.productName}${if (item.sizeName.isNotBlank()) " (${item.sizeName})" else ""} x${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = KitchenPaymentFormatters.formatVnd(item.unitPrice * item.quantity),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tạm tính:")
                    Text(KitchenPaymentFormatters.formatVnd(order.subTotal))
                }
                if (order.discountAmount > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Giảm giá (${order.promotionCode.orEmpty()}):")
                        Text(
                            KitchenPaymentFormatters.formatSignedDiscountVnd(order.discountAmount),
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tổng cộng:", fontWeight = FontWeight.Bold)
                    Text(
                        KitchenPaymentFormatters.formatVnd(order.finalTotal),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
        confirmButton = {
            Button(
                onClick = onExportPdf,
                enabled = !isExportingPdf && !isLoadingItems
            ) {
                if (isExportingPdf) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Đang xuất...")
                } else {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Xuất PDF")
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun PaymentHistoryScreenPreview() {
    CoffeeShopManagementSystemTheme {
        PaymentHistoryScreen(
            uiState = PaymentHistoryUiState(
                isLoading = false,
                searchQuery = "",
                filteredOrders = listOf(
                    Order(
                        orderId = "ORD001",
                        orderNumber = "HD-001",
                        tableName = "Bàn 01",
                        staffName = "Thu ngân A",
                        subTotal = 60000.0,
                        finalTotal = 60000.0,
                        paymentMethod = KitchenPaymentConstants.PAYMENT_METHOD_CASH,
                        status = KitchenPaymentConstants.ORDER_STATUS_PAID
                    )
                )
            ),
            onSearchQueryChanged = {},
            onSelectDateFilter = {},
            onSelectMethodFilter = {},
            onSelectOrder = {},
            onDismissOrderDetail = {},
            onExportSelectedOrderPdf = {},
            onDismissError = {},
            onDismissInfo = {}
        )
    }
}
