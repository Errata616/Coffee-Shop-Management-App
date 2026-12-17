package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.StockLogType
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.utils.QuantityFormatter

@Composable
fun StockAdjustRoute(
    onBack: () -> Unit,
    ingredientId: String? = null,
    viewModel: StockAdjustViewModel = hiltViewModel()
) {
    LaunchedEffect(ingredientId) {
        if (!ingredientId.isNullOrBlank()) {
            viewModel.initIngredient(ingredientId)
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.adjustSuccess) {
        if (uiState.adjustSuccess) {
            onBack()
        }
    }

    StockAdjustScreen(
        uiState = uiState,
        onBack = onBack,
        onTypeSelect = viewModel::onTypeSelect,
        onAmountChange = viewModel::onAmountChange,
        onNoteChange = viewModel::onNoteChange,
        onSubmit = viewModel::submitAdjustment,
        onClearError = viewModel::clearError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockAdjustScreen(
    uiState: StockAdjustUiState,
    onBack: () -> Unit,
    onTypeSelect: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClearError: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nhập / Điều chỉnh kho") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val ingredient = uiState.ingredient
        if (ingredient == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Không tìm thấy nguyên liệu.")
            }
            return@Scaffold
        }

        val parsedAmount = uiState.amountText.toDoubleOrNull()
        val projectedStock = when (uiState.selectedType) {
            StockLogType.IMPORT -> parsedAmount?.let { ingredient.stockQuantity + it }
            StockLogType.SPOILAGE -> parsedAmount?.let { (ingredient.stockQuantity - it).coerceAtLeast(0.0) }
            StockLogType.MANUAL_ADJUST -> parsedAmount
            else -> null
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = ingredient.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tồn kho hiện tại: ${QuantityFormatter.format(ingredient.stockQuantity)} ${ingredient.unit}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Text(
                text = "Loại thao tác",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedType == StockLogType.IMPORT,
                    onClick = { onTypeSelect(StockLogType.IMPORT) },
                    label = { Text("Nhập kho") }
                )
                FilterChip(
                    selected = uiState.selectedType == StockLogType.SPOILAGE,
                    onClick = { onTypeSelect(StockLogType.SPOILAGE) },
                    label = { Text("Hư hỏng/Hủy") }
                )
                FilterChip(
                    selected = uiState.selectedType == StockLogType.MANUAL_ADJUST,
                    onClick = { onTypeSelect(StockLogType.MANUAL_ADJUST) },
                    label = { Text("Kiểm kê") }
                )
            }

            val amountLabel = when (uiState.selectedType) {
                StockLogType.IMPORT -> "Số lượng nhập thêm (${ingredient.unit}) *"
                StockLogType.SPOILAGE -> "Số lượng hư hỏng/hủy (${ingredient.unit}) *"
                else -> "Số lượng thực tế sau kiểm kê (${ingredient.unit}) *"
            }

            OutlinedTextField(
                value = uiState.amountText,
                onValueChange = onAmountChange,
                label = { Text(amountLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (projectedStock != null && projectedStock >= 0.0) {
                Text(
                    text = "Tồn kho sau cập nhật: ${QuantityFormatter.format(projectedStock)} ${ingredient.unit}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            OutlinedTextField(
                value = uiState.note,
                onValueChange = onNoteChange,
                label = { Text("Ghi chú (lý do, nhà cung cấp...)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onSubmit,
                enabled = !uiState.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (uiState.isSubmitting) "Đang xử lý..." else "Xác nhận cập nhật kho")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StockAdjustScreenPreview() {
    CoffeeShopManagementSystemTheme {
        StockAdjustScreen(
            uiState = StockAdjustUiState(
                isLoading = false,
                ingredient = Ingredient(
                    ingredientId = "ING001",
                    name = "Cà phê hạt",
                    unit = "g",
                    stockQuantity = 5000.0
                )
            ),
            onBack = {},
            onTypeSelect = {},
            onAmountChange = {},
            onNoteChange = {},
            onSubmit = {},
            onClearError = {}
        )
    }
}
