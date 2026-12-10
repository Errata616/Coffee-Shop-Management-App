package com.example.coffeeshopmanagementsystem.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PromotionScreen(viewModel: PromotionViewModel) {
    val state = viewModel.uiState.collectAsState().value

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Quản lý Khuyến mãi", style = MaterialTheme.typography.headlineMedium)

        Button(onClick = { viewModel.addDummyPromotion() }) {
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
            onValueChange = { viewModel.onCodeChange(it) },
            label = { Text("Nhập mã") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.testSubTotal,
            onValueChange = { viewModel.onSubTotalChange(it) },
            label = { Text("Tổng tiền đơn hàng") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { viewModel.validatePromotion() },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Kiểm tra")
        }
        if (state.testResult != null) {
            Text(state.testResult, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
