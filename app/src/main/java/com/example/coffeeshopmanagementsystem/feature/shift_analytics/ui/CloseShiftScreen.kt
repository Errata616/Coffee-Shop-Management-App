package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.model.Shift
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@Composable
fun CloseShiftScreen(
    viewModel: CloseShiftViewModel,
    staffId: String,
    onSuccess: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    val state = viewModel.uiState.collectAsState().value

    LaunchedEffect(staffId) {
        viewModel.loadActiveShift(staffId)
    }

    if (state.isSuccess) {
        onSuccess()
    }

    CloseShiftContent(
        state = state,
        onActualCashChange = viewModel::onActualCashChange,
        onCloseShift = viewModel::closeShift,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloseShiftContent(
    state: CloseShiftState,
    onActualCashChange: (String) -> Unit,
    onCloseShift: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chốt ca làm việc") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (state.shift != null) {
                val expected = state.shift.openingCash + state.shift.totalCashSales
                Text("Tiền đầu ca: ${state.shift.openingCash}")
                Text("Doanh thu tiền mặt: ${state.shift.totalCashSales}")
                Text("Doanh thu QR: ${state.shift.totalQrSales}")
                Text("Tiền mặt dự kiến: $expected")
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = state.actualCash,
                    onValueChange = onActualCashChange,
                    label = { Text("Tiền thực tế trong két") },
                    modifier = Modifier.fillMaxWidth()
                )

                val actual = state.actualCash.toDoubleOrNull() ?: 0.0
                val discrepancy = actual - expected
                Text("Chênh lệch: $discrepancy", color = if (discrepancy < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)

                if (state.errorMessage != null) {
                    Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onCloseShift,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.isSubmitting) "Đang xử lý..." else "Chốt ca")
                }
            } else {
                Text(state.errorMessage ?: "Không rõ lỗi", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CloseShiftScreenPreview() {
    CoffeeShopManagementSystemTheme {
        CloseShiftContent(
            state = CloseShiftState(
                shift = Shift(
                    shiftId = "SHIFT001",
                    openingCash = 500000.0,
                    totalCashSales = 1200000.0,
                    totalQrSales = 800000.0
                )
            ),
            onActualCashChange = {},
            onCloseShift = {}
        )
    }
}