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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
fun CloseShiftScreen(
    viewModel: CloseShiftViewModel = hiltViewModel(),
    staffId: String,
    onSuccess: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(staffId) {
        viewModel.loadActiveShift(staffId)
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.consumeSuccess()
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chốt ca làm việc") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.shift != null -> {
                    val shift = state.shift!!
                    val expected = shift.openingCash + shift.totalCashSales

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (shift.staffName.isNotBlank()) {
                                ShiftSummaryRow("Nhân viên", shift.staffName)
                            }
                            if (shift.openedAt > 0L) {
                                ShiftSummaryRow("Giờ mở ca", DateUtils.formatDateTime(shift.openedAt))
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            ShiftSummaryRow("Tiền đầu ca", CurrencyFormatter.formatVnd(shift.openingCash))
                            ShiftSummaryRow("Doanh thu tiền mặt", CurrencyFormatter.formatVnd(shift.totalCashSales))
                            ShiftSummaryRow("Doanh thu VietQR", CurrencyFormatter.formatVnd(shift.totalQrSales))
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            ShiftSummaryRow("Tiền mặt dự kiến", CurrencyFormatter.formatVnd(expected))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.actualCash,
                        onValueChange = { viewModel.onActualCashChange(it) },
                        label = { Text("Tiền thực tế trong két (VND)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val actual = state.actualCash.trim().toDoubleOrNull()
                    if (actual != null) {
                        val discrepancy = actual - expected
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chênh lệch: ${CurrencyFormatter.formatVnd(discrepancy)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (discrepancy < 0.0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }

                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.closeShift() },
                        enabled = !state.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isSubmitting) "Đang xử lý..." else "Chốt ca")
                    }
                }

                else -> {
                    Text(
                        text = state.errorMessage ?: "Không có thông tin ca làm việc",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(onClick = { viewModel.loadActiveShift(staffId) }) {
                        Text("Tải lại")
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.titleSmall)
    }
}
