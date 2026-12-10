package com.example.coffeeshopmanagementsystem.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OpenShiftScreen(
    viewModel: OpenShiftViewModel,
    staffId: String,
    staffName: String,
    onSuccess: () -> Unit
) {
    val state = viewModel.uiState.collectAsState().value

    if (state.isSuccess) {
        onSuccess()
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Mở ca làm việc", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.openingCash,
            onValueChange = { viewModel.onOpeningCashChange(it) },
            label = { Text("Tiền đầu ca (VND)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.note,
            onValueChange = { viewModel.onNoteChange(it) },
            label = { Text("Ghi chú") },
            modifier = Modifier.fillMaxWidth()
        )

        if (state.errorMessage != null) {
            Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.openShift(staffId, staffName) },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSubmitting) "Đang xử lý..." else "Mở ca")
        }
    }
}
