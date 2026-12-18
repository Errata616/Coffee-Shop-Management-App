package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.coffeeshopmanagementsystem.core.utils.CurrencyFormatter
import com.example.coffeeshopmanagementsystem.core.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromotionScreen(
    viewModel: PromotionViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý Khuyến mãi") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.errorMessage != null) {
                item {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (state.actionMessage != null) {
                item {
                    Text(
                        text = state.actionMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Tạo mã khuyến mãi mới", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = state.newCode,
                            onValueChange = { viewModel.onNewCodeChange(it) },
                            label = { Text("Mã khuyến mãi (VD: GIAM20)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = state.newTitle,
                            onValueChange = { viewModel.onNewTitleChange(it) },
                            label = { Text("Mô tả chương trình") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = state.newDiscountType == "FIXED",
                                onClick = { viewModel.onNewDiscountTypeChange("FIXED") },
                                label = { Text("Giảm tiền (VND)") }
                            )
                            FilterChip(
                                selected = state.newDiscountType == "PERCENT",
                                onClick = { viewModel.onNewDiscountTypeChange("PERCENT") },
                                label = { Text("Giảm phần trăm (%)") }
                            )
                        }

                        OutlinedTextField(
                            value = state.newDiscountValue,
                            onValueChange = { viewModel.onNewDiscountValueChange(it) },
                            label = {
                                Text(
                                    if (state.newDiscountType == "PERCENT") {
                                        "Phần trăm giảm (0 - 100)"
                                    } else {
                                        "Số tiền giảm (VND)"
                                    }
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = state.newMinOrderValue,
                            onValueChange = { viewModel.onNewMinOrderValueChange(it) },
                            label = { Text("Đơn tối thiểu (VND)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (state.newDiscountType == "PERCENT") {
                            OutlinedTextField(
                                value = state.newMaxDiscount,
                                onValueChange = { viewModel.onNewMaxDiscountChange(it) },
                                label = { Text("Giảm tối đa (VND, tùy chọn)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = state.newDurationDays,
                            onValueChange = { viewModel.onNewDurationDaysChange(it) },
                            label = { Text("Số ngày hiệu lực") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.createPromotion() },
                                enabled = !state.isSubmitting,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (state.isSubmitting) "Đang lưu..." else "Lưu mã mới")
                            }
                            OutlinedButton(
                                onClick = { viewModel.addDummyPromotion() },
                                enabled = !state.isSubmitting
                            ) {
                                Text("Thêm mã mẫu")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Danh sách mã đang hoạt động (${state.promotions.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.promotions.isEmpty()) {
                item {
                    Text(
                        text = "Chưa có mã khuyến mãi nào đang hoạt động.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(
                    items = state.promotions,
                    key = { it.promotionId.ifBlank { it.code } }
                ) { promo ->
                    val discountLabel = if (promo.discountType.equals("PERCENT", ignoreCase = true)) {
                        val maxText = promo.maxDiscountAmount?.let {
                            " (tối đa ${CurrencyFormatter.formatVnd(it)})"
                        }.orEmpty()
                        "Giảm ${promo.discountValue.toInt()}%$maxText"
                    } else {
                        "Giảm ${CurrencyFormatter.formatVnd(promo.discountValue)}"
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Mã: ${promo.code}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                TextButton(
                                    onClick = { viewModel.deactivatePromotion(promo.promotionId) },
                                    enabled = !state.isSubmitting && promo.promotionId.isNotBlank()
                                ) {
                                    Text("Tắt mã")
                                }
                            }
                            Text(text = promo.title, style = MaterialTheme.typography.bodyMedium)
                            Text(text = discountLabel, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Đơn tối thiểu: ${CurrencyFormatter.formatVnd(promo.minOrderValue)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (promo.startDate > 0L && promo.endDate > 0L) {
                                Text(
                                    text = "Hiệu lực: ${DateUtils.formatDateTime(promo.startDate)} - ${DateUtils.formatDateTime(promo.endDate)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Thử nghiệm áp dụng mã", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = state.testCode,
                    onValueChange = { viewModel.onCodeChange(it) },
                    label = { Text("Nhập mã cần thử") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.testSubTotal,
                    onValueChange = { viewModel.onSubTotalChange(it) },
                    label = { Text("Tổng tiền đơn hàng (VND)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { viewModel.validatePromotion() },
                    enabled = !state.isValidating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(if (state.isValidating) "Đang kiểm tra..." else "Kiểm tra mã")
                }
                if (state.testResult != null) {
                    Text(
                        text = state.testResult.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}
