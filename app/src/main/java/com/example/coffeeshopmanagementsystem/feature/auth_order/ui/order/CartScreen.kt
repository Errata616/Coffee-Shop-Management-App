package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.order

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.utils.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    tableName: String = "Bàn 01",
    onCheckoutSuccess: () -> Unit = {}
) {
    var promoCode by remember { mutableStateOf("") }
    var discountMessage by remember { mutableStateOf<String?>(null) }
    var discountAmount by remember { mutableStateOf(0.0) }
    
    val subTotal = 60000.0
    val finalTotal = subTotal - discountAmount

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Giỏ hàng - $tableName") },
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
                        onClick = onCheckoutSuccess,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Xác nhận đặt món")
                    }
                }
            }
        }
    ) {
        paddingValues ->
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

            // Mock cart items
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cà phê sữa đá", style = MaterialTheme.typography.bodyLarge)
                            Text("Size M, Ít đá", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            Text(CurrencyFormatter.formatVnd(30000.0), color = MaterialTheme.colorScheme.primary)
                        }
                        Text("x2", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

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
                                    }

                                    else {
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
