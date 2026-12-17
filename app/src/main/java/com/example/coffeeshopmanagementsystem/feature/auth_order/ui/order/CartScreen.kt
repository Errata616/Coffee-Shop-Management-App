package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.order

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.utils.CurrencyFormatter
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.CartRepository
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.OrderRepository
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartRepository: CartRepository? = null,
    orderRepository: OrderRepository? = null,
    tableId: String = "t1",
    tableName: String = "Bàn 01",
    staffName: String = "Staff",
    staffId: String = "staff_001",
    onCheckoutSuccess: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val cartItems by cartRepository?.cartItems?.collectAsState() ?: remember { mutableStateOf(emptyList()) }
    var promoCode by remember { mutableStateOf("") }
    var discountMessage by remember { mutableStateOf<String?>(null) }
    var discountAmount by remember { mutableStateOf(0.0) }
    var isSubmitting by remember { mutableStateOf(false) }

    val subTotal = cartItems.sumOf { it.totalPrice }
    val finalTotal = (subTotal - discountAmount).coerceAtLeast(0.0)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Giỏ hàng - $tableName") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tạm tính:")
                        Text(CurrencyFormatter.formatVnd(subTotal))
                    }
                    if (discountAmount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Giảm giá:", color = MaterialTheme.colorScheme.primary)
                            Text("-${CurrencyFormatter.formatVnd(discountAmount)}", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tổng cộng:", style = MaterialTheme.typography.titleMedium)
                        Text(CurrencyFormatter.formatVnd(finalTotal), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }

                    Button(
                        onClick = {
                            if (cartItems.isEmpty() || isSubmitting) return@Button
                            isSubmitting = true
                            coroutineScope.launch {
                                try {
                                    val now = System.currentTimeMillis()
                                    val order = Order(
                                        orderNumber = "HD$now",
                                        tableId = tableId,
                                        tableName = tableName,
                                        staffId = staffId,
                                        staffName = staffName,
                                        subTotal = subTotal,
                                        discountAmount = discountAmount,
                                        finalTotal = finalTotal,
                                        status = KitchenPaymentConstants.ORDER_STATUS_PAID,
                                        paymentMethod = KitchenPaymentConstants.PAYMENT_METHOD_CASH,
                                        orderType = KitchenPaymentConstants.ORDER_TYPE_DINE_IN,
                                        createdAt = now,
                                        paidAt = now
                                    )

                                    val orderItems = cartItems.map { cartItem ->
                                        OrderItem(
                                            productId = cartItem.product.productId,
                                            productName = cartItem.product.name,
                                            tableName = tableName,
                                            unitPrice = cartItem.unitPrice,
                                            quantity = cartItem.quantity,
                                            prepStatus = KitchenPaymentConstants.PREP_STATUS_PENDING,
                                            createdAt = now
                                        )
                                    }

                                    val result = orderRepository?.createOrder(order, orderItems)
                                        ?: Result.failure(IllegalStateException("Không thể kết nối kho đơn hàng."))
                                    result.onSuccess {
                                        cartRepository?.clearCart()
                                        onCheckoutSuccess()
                                    }.onFailure { error ->
                                        snackbarHostState.showSnackbar(
                                            error.localizedMessage ?: "Không thể lưu đơn hàng. Vui lòng thử lại."
                                        )
                                    }
                                } finally {
                                    isSubmitting = false
                                }
                            }
                        },
                        enabled = cartItems.isNotEmpty() && !isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Xác nhận đặt món")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Danh sách món trong đơn", style = MaterialTheme.typography.titleMedium)
            }

            if (cartItems.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Giỏ hàng chưa có món nào.\nVui lòng chọn món từ thực đơn.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            } else {
                items(cartItems) { cartItem ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cartItem.product.name, style = MaterialTheme.typography.bodyLarge)
                                Text(CurrencyFormatter.formatVnd(cartItem.unitPrice), color = MaterialTheme.colorScheme.primary)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(onClick = {
                                    cartRepository?.updateQuantity(cartItem.key, cartItem.quantity - 1)
                                }) {
                                    Icon(Icons.Default.Remove, contentDescription = "Giảm số lượng")
                                }

                                Text(
                                    text = "${cartItem.quantity}",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                IconButton(onClick = {
                                    cartRepository?.updateQuantity(cartItem.key, cartItem.quantity + 1)
                                }) {
                                    Icon(Icons.Default.Add, contentDescription = "Tăng số lượng")
                                }

                                IconButton(onClick = {
                                    cartRepository?.removeItem(cartItem.key)
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Xóa món", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            if (cartItems.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Mã giảm giá / Khuyến mãi", style = MaterialTheme.typography.titleSmall)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = promoCode,
                                    onValueChange = { promoCode = it },
                                    label = { Text("Nhập mã (VD: GIAM20)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (promoCode.trim().uppercase() == "GIAM20") {
                                            discountAmount = subTotal * 0.2
                                            discountMessage = "Áp dụng mã GIAM20 thành công (-20%)!"
                                        } else {
                                            discountMessage = "Mã giảm giá không hợp lệ!"
                                            discountAmount = 0.0
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Text("Áp dụng")
                                }
                            }
                            if (discountMessage != null) {
                                Text(
                                    text = discountMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (discountAmount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    CoffeeShopManagementSystemTheme {
        CartScreen()
    }
}
