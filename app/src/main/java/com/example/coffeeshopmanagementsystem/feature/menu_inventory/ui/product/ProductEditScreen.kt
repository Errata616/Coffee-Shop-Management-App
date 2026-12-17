package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.product

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.utils.CurrencyFormatter
import com.example.coffeeshopmanagementsystem.core.utils.QuantityFormatter

@Composable
fun ProductEditRoute(
    onBack: () -> Unit,
    productId: String? = null,
    viewModel: ProductEditViewModel = hiltViewModel()
) {
    LaunchedEffect(productId) {
        viewModel.initProduct(productId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onBack()
        }
    }

    ProductEditScreen(
        uiState = uiState,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onCategorySelect = viewModel::onCategorySelect,
        onBasePriceChange = viewModel::onBasePriceChange,
        onImageUrlChange = viewModel::onImageUrlChange,
        onAvailabilityChange = viewModel::onAvailabilityChange,
        onAddSize = viewModel::addSize,
        onRemoveSize = viewModel::removeSize,
        onAddTopping = viewModel::addTopping,
        onRemoveTopping = viewModel::removeTopping,
        onAddRecipeItem = viewModel::addOrUpdateRecipeItem,
        onRemoveRecipeItem = viewModel::removeRecipeItem,
        onSave = viewModel::saveProduct,
        onClearError = viewModel::clearError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditScreen(
    uiState: ProductEditUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onBasePriceChange: (String) -> Unit,
    onImageUrlChange: (String) -> Unit,
    onAvailabilityChange: (Boolean) -> Unit,
    onAddSize: (String, String) -> Unit,
    onRemoveSize: (Int) -> Unit,
    onAddTopping: (String, String) -> Unit,
    onRemoveTopping: (Int) -> Unit,
    onAddRecipeItem: (Ingredient, String) -> Unit,
    onRemoveRecipeItem: (Int) -> Unit,
    onSave: () -> Unit,
    onClearError: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSizeDialog by remember { mutableStateOf(false) }
    var showAddToppingDialog by remember { mutableStateOf(false) }
    var showAddRecipeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditMode) "Cập nhật món" else "Thêm món mới") },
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = { Text("Tên món *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            CategoryDropdown(
                selectedCategoryId = uiState.categoryId,
                categories = uiState.categories,
                onSelect = onCategorySelect
            )

            OutlinedTextField(
                value = uiState.basePriceText,
                onValueChange = onBasePriceChange,
                label = { Text("Giá gốc (VNĐ) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.imageUrl,
                    onValueChange = onImageUrlChange,
                    label = { Text("URL ảnh món") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = uiState.imageUrl,
                            contentDescription = "Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Default.LocalCafe, contentDescription = null)
                    }
                }
            }

            if (uiState.recipe.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Đang mở bán (khi chưa gắn công thức)")
                    Switch(checked = uiState.isAvailable, onCheckedChange = onAvailabilityChange)
                }
            }

            HorizontalDivider()

            OptionSection(
                title = "Kích cỡ (Size)",
                items = uiState.sizes.map { "${it.name} (+${CurrencyFormatter.formatVnd(it.extraPrice)})" },
                onAddClick = { showAddSizeDialog = true },
                onRemove = onRemoveSize
            )

            OptionSection(
                title = "Topping thêm",
                items = uiState.toppings.map { "${it.name} (+${CurrencyFormatter.formatVnd(it.extraPrice)})" },
                onAddClick = { showAddToppingDialog = true },
                onRemove = onRemoveTopping
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val unitLookup = remember(uiState.ingredients) {
                        uiState.ingredients.associate { it.ingredientId to it.unit }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Công thức trừ kho",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(onClick = { showAddRecipeDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(" Thêm NL")
                        }
                    }
                    Text(
                        text = "Lưu ý: Mỗi món dùng 1 công thức cố định; size và topping không làm đổi lượng nguyên liệu bị trừ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (uiState.recipe.isEmpty()) {
                        Text(
                            text = "Chưa gắn nguyên liệu nào.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        uiState.recipe.forEachIndexed { index, item ->
                            val unit = unitLookup[item.ingredientId] ?: ""
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• ${item.ingredientId}: ${QuantityFormatter.format(item.quantityRequired)} $unit",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IconButton(onClick = { onRemoveRecipeItem(index) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Xóa nguyên liệu")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSave,
                enabled = !uiState.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (uiState.isSubmitting) "Đang lưu..." else "Lưu thông tin món")
            }
        }
    }

    if (showAddSizeDialog) {
        OptionInputDialog(
            title = "Thêm Size",
            nameLabel = "Tên size (S, M, L...)",
            onDismiss = { showAddSizeDialog = false },
            onConfirm = { name, price ->
                onAddSize(name, price)
                showAddSizeDialog = false
            }
        )
    }

    if (showAddToppingDialog) {
        OptionInputDialog(
            title = "Thêm Topping",
            nameLabel = "Tên topping",
            onDismiss = { showAddToppingDialog = false },
            onConfirm = { name, price ->
                onAddTopping(name, price)
                showAddToppingDialog = false
            }
        )
    }

    if (showAddRecipeDialog) {
        RecipeInputDialog(
            ingredients = uiState.ingredients,
            onDismiss = { showAddRecipeDialog = false },
            onConfirm = { ingredient, qty ->
                onAddRecipeItem(ingredient, qty)
                showAddRecipeDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    selectedCategoryId: String,
    categories: List<Category>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = categories.firstOrNull { it.categoryId == selectedCategoryId }?.name ?: "Chọn danh mục"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Danh mục *") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = {
                        onSelect(category.categoryId)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun OptionSection(
    title: String,
    items: List<String>,
    onAddClick: () -> Unit,
    onRemove: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" Thêm")
            }
        }
        if (items.isEmpty()) {
            Text(
                text = "Chưa có mục nào.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            items.forEachIndexed { index, label ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = { onRemove(index) }) {
                        Icon(Icons.Default.Close, contentDescription = "Xóa")
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionInputDialog(
    title: String,
    nameLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var extraPrice by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(nameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = extraPrice,
                    onValueChange = { extraPrice = it },
                    label = { Text("Giá cộng thêm (VNĐ)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, extraPrice) }) {
                Text("Thêm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeInputDialog(
    ingredients: List<Ingredient>,
    onDismiss: () -> Unit,
    onConfirm: (Ingredient, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selected by remember(ingredients) { mutableStateOf(ingredients.firstOrNull()) }
    var quantityText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Thêm nguyên liệu công thức") },
        text = {
            if (ingredients.isEmpty()) {
                Text("Kho chưa có nguyên liệu nào. Hãy tạo nguyên liệu ở màn hình Kho trước.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selected?.let { "${it.name} (${it.unit})" } ?: "Chọn nguyên liệu",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Nguyên liệu") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            ingredients.forEach { ing ->
                                DropdownMenuItem(
                                    text = { Text("${ing.name} (${ing.unit})") },
                                    onClick = {
                                        selected = ing
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Định lượng cho 1 ly (${selected?.unit ?: ""})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selected?.let { onConfirm(it, quantityText) } },
                enabled = selected != null
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ProductEditScreenPreview() {
    CoffeeShopManagementSystemTheme {
        ProductEditScreen(
            uiState = ProductEditUiState(
                isLoading = false,
                name = "Cà phê sữa đá",
                basePriceText = "30000"
            ),
            onBack = {},
            onNameChange = {},
            onCategorySelect = {},
            onBasePriceChange = {},
            onImageUrlChange = {},
            onAvailabilityChange = {},
            onAddSize = { _, _ -> },
            onRemoveSize = {},
            onAddTopping = { _, _ -> },
            onRemoveTopping = {},
            onAddRecipeItem = { _, _ -> },
            onRemoveRecipeItem = {},
            onSave = {},
            onClearError = {}
        )
    }
}
