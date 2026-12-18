package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.theme.ErrorRed
import com.example.coffeeshopmanagementsystem.core.theme.MintAvailable
import com.example.coffeeshopmanagementsystem.core.theme.WarningAmber
import com.example.coffeeshopmanagementsystem.core.utils.DateUtils
import com.example.coffeeshopmanagementsystem.core.utils.QuantityFormatter
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.domain.RecipeStockCalculator

@Composable
fun IngredientRoute(
    onBack: () -> Unit,
    onAdjustStock: (String) -> Unit,
    onOpenStockLogs: (String?) -> Unit,
    viewModel: IngredientViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    IngredientScreen(
        uiState = uiState,
        onBack = onBack,
        onAdjustStock = onAdjustStock,
        onOpenStockLogs = onOpenStockLogs,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onToggleOnlyLowStock = viewModel::onToggleOnlyLowStock,
        onOpenAdd = viewModel::openAddDialog,
        onOpenEdit = viewModel::openEditDialog,
        onDismissEdit = viewModel::dismissEditDialog,
        onSaveIngredient = viewModel::saveIngredient,
        onClearMessages = viewModel::clearMessages
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientScreen(
    uiState: IngredientUiState,
    onBack: () -> Unit,
    onAdjustStock: (String) -> Unit,
    onOpenStockLogs: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleOnlyLowStock: (Boolean) -> Unit,
    onOpenAdd: () -> Unit,
    onOpenEdit: (Ingredient) -> Unit,
    onDismissEdit: () -> Unit,
    onSaveIngredient: (name: String, unit: String, stock: String, threshold: String) -> Unit,
    onClearMessages: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onClearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kho nguyên liệu") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    IconButton(onClick = { onOpenStockLogs(null) }) {
                        Icon(Icons.Default.History, contentDescription = "Lịch sử kho")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onOpenAdd) {
                Icon(Icons.Default.Add, contentDescription = "Thêm nguyên liệu")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Tìm nguyên liệu...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Xóa tìm kiếm")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !uiState.onlyLowStock,
                    onClick = { onToggleOnlyLowStock(false) },
                    label = { Text("Tất cả") }
                )
                FilterChip(
                    selected = uiState.onlyLowStock,
                    onClick = { onToggleOnlyLowStock(true) },
                    label = { Text("Sắp hết (${uiState.lowStockCount})") },
                    leadingIcon = {
                        if (uiState.lowStockCount > 0) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber)
                        }
                    }
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    uiState.ingredients.isEmpty() -> {
                        Text(
                            text = "Không có nguyên liệu phù hợp.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.ingredients, key = { it.ingredientId }) { ingredient ->
                                IngredientCard(
                                    ingredient = ingredient,
                                    onAdjust = { onAdjustStock(ingredient.ingredientId) },
                                    onEdit = { onOpenEdit(ingredient) },
                                    onViewLogs = { onOpenStockLogs(ingredient.ingredientId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showEditDialog && uiState.editingIngredient != null) {
        IngredientEditDialog(
            initial = uiState.editingIngredient,
            isSubmitting = uiState.isSubmitting,
            onDismiss = onDismissEdit,
            onSave = onSaveIngredient
        )
    }
}

@Composable
private fun IngredientCard(
    ingredient: Ingredient,
    onAdjust: () -> Unit,
    onEdit: () -> Unit,
    onViewLogs: () -> Unit
) {
    val isOut = ingredient.stockQuantity <= 0.0
    val isLow = RecipeStockCalculator.isLowStock(ingredient)
    val badgeColor = when {
        isOut -> ErrorRed
        isLow -> WarningAmber
        else -> MintAvailable
    }
    val badgeText = when {
        isOut -> "Hết hàng"
        isLow -> "Sắp hết"
        else -> "Ổn định"
    }

    val stockRatio = when {
        ingredient.stockQuantity <= 0.0 -> 0f
        ingredient.minThreshold <= 0.0 -> 1f
        else -> (ingredient.stockQuantity / (ingredient.minThreshold * 2.0)).toFloat().coerceIn(0f, 1f)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isOut || isLow) badgeColor.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ingredient.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tồn: ${QuantityFormatter.format(ingredient.stockQuantity)} ${ingredient.unit} • Ngưỡng: ${QuantityFormatter.format(ingredient.minThreshold)} ${ingredient.unit}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Cập nhật: ${DateUtils.formatDateTime(ingredient.lastUpdated)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = badgeColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { stockRatio },
                color = badgeColor,
                trackColor = badgeColor.copy(alpha = 0.15f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onAdjust,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nhập / Điều chỉnh")
                }
                IconButton(onClick = onViewLogs) {
                    Icon(Icons.Default.History, contentDescription = "Lịch sử")
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Sửa thông tin")
                }
            }
        }
    }
}

@Composable
private fun IngredientEditDialog(
    initial: Ingredient,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    val isNew = initial.ingredientId.isBlank()
    var name by remember(initial) { mutableStateOf(initial.name) }
    var unit by remember(initial) { mutableStateOf(initial.unit) }
    var stockText by remember(initial) { mutableStateOf(QuantityFormatter.format(initial.stockQuantity)) }
    var thresholdText by remember(initial) { mutableStateOf(QuantityFormatter.format(initial.minThreshold)) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text(if (isNew) "Thêm nguyên liệu" else "Sửa thông tin nguyên liệu") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên nguyên liệu *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Đơn vị (g, ml, hộp, túi...) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isNew) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        label = { Text("Tồn kho ban đầu") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "Để thay đổi số lượng tồn kho, hãy dùng nút \"Nhập / Điều chỉnh\" để ghi đúng lịch sử kho.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = thresholdText,
                    onValueChange = { thresholdText = it },
                    label = { Text("Ngưỡng cảnh báo sắp hết") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, unit, stockText, thresholdText) },
                enabled = !isSubmitting
            ) {
                Text(if (isSubmitting) "Đang lưu..." else "Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Hủy")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun IngredientScreenPreview() {
    CoffeeShopManagementSystemTheme {
        IngredientScreen(
            uiState = IngredientUiState(
                isLoading = false,
                ingredients = listOf(
                    Ingredient(
                        ingredientId = "ING001",
                        name = "Cà phê hạt",
                        unit = "g",
                        stockQuantity = 5000.0,
                        minThreshold = 1000.0
                    )
                )
            ),
            onBack = {},
            onAdjustStock = {},
            onOpenStockLogs = {},
            onSearchQueryChange = {},
            onToggleOnlyLowStock = {},
            onOpenAdd = {},
            onOpenEdit = {},
            onDismissEdit = {},
            onSaveIngredient = { _, _, _, _ -> },
            onClearMessages = {}
        )
    }
}
