package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onBackClick: () -> Unit = {}
) {
    val state = viewModel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewModel.loadAnalytics()
    }

    DashboardContent(
        state = state,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    state: DashboardState,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tổng quan doanh thu") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(modifier = Modifier.padding(paddingValues).padding(16.dp).fillMaxSize()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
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
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    CoffeeShopManagementSystemTheme {
        DashboardContent(
            state = DashboardState(
                isLoading = false,
                totalRevenue = 2000000.0,
                cashRatio = 60,
                qrRatio = 40,
                topProducts = mapOf("Cà phê sữa đá" to 50, "Trà đào cam sả" to 30)
            )
        )
    }
}