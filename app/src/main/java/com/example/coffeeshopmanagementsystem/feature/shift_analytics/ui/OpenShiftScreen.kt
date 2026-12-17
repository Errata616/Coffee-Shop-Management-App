package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@Composable
fun OpenShiftScreen(
    viewModel: OpenShiftViewModel,
    staffId: String,
    staffName: String,
    onSuccess: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    val state = viewModel.uiState.collectAsState().value

    if (state.isSuccess) {
        onSuccess()
    }

    OpenShiftContent(
        state = state,
        onOpeningCashChange = viewModel::onOpeningCashChange,
        onNoteChange = viewModel::onNoteChange,
        onOpenShift = { viewModel.openShift(staffId, staffName) },
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenShiftContent(
    state: OpenShiftState,
    onOpeningCashChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onOpenShift: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mở ca làm việc") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            OutlinedTextField(
                value = state.openingCash,
                onValueChange = onOpeningCashChange,
                label = { Text("Tiền đầu ca (VND)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = state.note,
                onValueChange = onNoteChange,
                label = { Text("Ghi chú") },
                modifier = Modifier.fillMaxWidth()
            )

            if (state.errorMessage != null) {
                Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onOpenShift,
                enabled = !state.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isSubmitting) "Đang xử lý..." else "Mở ca")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OpenShiftScreenPreview() {
    CoffeeShopManagementSystemTheme {
        OpenShiftContent(
            state = OpenShiftState(
                openingCash = "500000"
            ),
            onOpeningCashChange = {},
            onNoteChange = {},
            onOpenShift = {}
        )
    }
}