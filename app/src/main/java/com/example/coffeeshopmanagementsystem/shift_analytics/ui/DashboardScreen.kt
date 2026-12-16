package com.example.coffeeshopmanagementsystem.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state = viewModel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewModel.loadAnalytics()
    }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        item {
            Text("Tổng quan doanh thu", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tổng doanh thu: ${state.totalRevenue}", style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        item {
            Text("Tỷ lệ thanh toán:", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tiền mặt: ${state.cashRatio}%")
                Text("VietQR: ${state.qrRatio}%")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Text("Món bán chạy nhất:", style = MaterialTheme.typography.titleMedium)
        }

        items(state.topProducts.entries.toList()) { entry ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(entry.key)
                Text("Số lượng: ${entry.value}")
            }
            HorizontalDivider()
        }
    }
}
