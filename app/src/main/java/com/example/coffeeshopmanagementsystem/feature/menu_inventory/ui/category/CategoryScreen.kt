package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.category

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@Composable
fun CategoryRoute(
    onBack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CategoryScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenAdd = viewModel::openAddDialog,
        onOpenEdit = viewModel::openEditDialog,
        onDismissEdit = viewModel::dismissEditDialog,
        onSaveCategory = viewModel::saveCategory,
        onToggleActive = viewModel::toggleCategoryActive,
        onRequestDelete = viewModel::requestDelete,
        onDismissDelete = viewModel::dismissDelete,
        onConfirmDelete = viewModel::confirmDelete,
        onClearMessages = viewModel::clearMessages
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    uiState: CategoryUiState,
    onBack: () -> Unit,
    onOpenAdd: () -> Unit,
    onOpenEdit: (Category) -> Unit,
    onDismissEdit: () -> Unit,
    onSaveCategory: (name: String, sortOrder: String, isActive: Boolean) -> Unit,
    onToggleActive: (Category, Boolean) -> Unit,
    onRequestDelete: (Category) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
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
                title = { Text("Quản lý danh mục") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onOpenAdd) {
                Icon(Icons.Default.Add, contentDescription = "Thêm danh mục")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.categories.isEmpty() -> {
                    Text(
                        text = "Chưa có danh mục nào. Nhấn + để tạo mới.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.categories, key = { it.categoryId }) { category ->
                            CategoryItemCard(
                                category = category,
                                onToggleActive = { onToggleActive(category, it) },
                                onEdit = { onOpenEdit(category) },
                                onDelete = { onRequestDelete(category) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showEditDialog && uiState.editingCategory != null) {
        CategoryEditDialog(
            initial = uiState.editingCategory,
            isSubmitting = uiState.isSubmitting,
            onDismiss = onDismissEdit,
            onSave = onSaveCategory
        )
    }

    uiState.deletingCategory?.let { category ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Xóa danh mục") },
            text = { Text("Bạn chắc chắn muốn xóa danh mục \"${category.name}\"?") },
            confirmButton = {
                Button(onClick = onConfirmDelete, enabled = !uiState.isSubmitting) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete, enabled = !uiState.isSubmitting) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun CategoryItemCard(
    category: Category,
    onToggleActive: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Thứ tự: ${category.sortOrder} • ${if (category.isActive) "Đang hiển thị" else "Đang ẩn"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = category.isActive,
                onCheckedChange = onToggleActive
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Sửa danh mục")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Xóa danh mục",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CategoryEditDialog(
    initial: Category,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial.name) }
    var sortOrderText by remember(initial) { mutableStateOf(initial.sortOrder.toString()) }
    var isActive by remember(initial) { mutableStateOf(initial.isActive) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(if (initial.categoryId.isBlank()) "Thêm danh mục" else "Cập nhật danh mục")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên danh mục *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sortOrderText,
                    onValueChange = { sortOrderText = it },
                    label = { Text("Thứ tự hiển thị") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Hiển thị trên menu")
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, sortOrderText, isActive) },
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
fun CategoryScreenPreview() {
    CoffeeShopManagementSystemTheme {
        CategoryScreen(
            uiState = CategoryUiState(
                isLoading = false,
                categories = listOf(
                    Category(categoryId = "CAT001", name = "Cà phê", sortOrder = 1, isActive = true),
                    Category(categoryId = "CAT002", name = "Trà sữa", sortOrder = 2, isActive = true)
                )
            ),
            onBack = {},
            onOpenAdd = {},
            onOpenEdit = {},
            onDismissEdit = {},
            onSaveCategory = { _, _, _ -> },
            onToggleActive = { _, _ -> },
            onRequestDelete = {},
            onDismissDelete = {},
            onConfirmDelete = {},
            onClearMessages = {}
        )
    }
}
