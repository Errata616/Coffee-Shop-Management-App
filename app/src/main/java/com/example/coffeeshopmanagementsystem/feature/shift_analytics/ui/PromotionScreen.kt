package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@Composable
fun PromotionScreen(
    viewModel: PromotionViewModel,
    onBackClick: () -> Unit = {}
) {
    val state = viewModel.uiState.collectAsState().value

    PromotionContent(
        state = state,
        onAddDummyPromotion = viewModel::addDummyPromotion,
        onCodeChange = viewModel::onCodeChange,
        onSubTotalChange = viewModel::onSubTotalChange,
        onValidatePromotion = viewModel::validatePromotion,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromotionContent(
    state: PromotionState,
    onAddDummyPromotion: () -> Unit,
    onCodeChange: (String) -> Unit,
    onSubTotalChange: (String) -> Unit,
    onValidatePromotion: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý Khuyến mãi") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            Button(onClick = onAddDummyPromotion) {
                Text("Thêm Khuyến mãi mẫu")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Danh sách mã đang hoạt động:")
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(state.promotions) { promo ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("Mã: ${promo.code}", style = MaterialTheme.typography.titleMedium)
                            Text(promo.title)
                            Text("Giảm: ${promo.discountValue} (${promo.discountType})")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Thử nghiệm Mã:", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.testCode,
                onValueChange = onCodeChange,
                label = { Text("Nhập mã") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.testSubTotal,
                onValueChange = onSubTotalChange,
                label = { Text("Tổng tiền đơn hàng") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onValidatePromotion,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Kiểm tra")
            }
            if (state.testResult != null) {
                Text(state.testResult, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PromotionScreenPreview() {
    CoffeeShopManagementSystemTheme {
        PromotionContent(
            state = PromotionState(
                promotions = listOf(
                    Promotion(
                        code = "GIAM20K",
                        title = "Giảm 20k cho đơn từ 100k",
                        discountType = "FIXED",
                        discountValue = 20000.0
                    )
                )
            ),
            onAddDummyPromotion = {},
            onCodeChange = {},
            onSubTotalChange = {},
            onValidatePromotion = {}
        )
    }
}