package com.example.coffeeshopmanagementsystem.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CloseShiftScreen(
    viewModel: CloseShiftViewModel,
    staffId: String,
    onSuccess: () -> Unit
) {
    val state = viewModel.uiState.collectAsState().value

    LaunchedEffect(staffId) {
        viewModel.loadActiveShift(staffId)
    }

    if (state.isSuccess) {
        onSuccess()
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Chốt ca làm việc", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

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
                onValueChange = { viewModel.onActualCashChange(it) },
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
                onClick = { viewModel.closeShift() },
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
