package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.theme.ErrorRed
import com.example.coffeeshopmanagementsystem.core.theme.MintAvailable
import com.example.coffeeshopmanagementsystem.core.utils.CurrencyFormatter

@Composable
fun ProductListRoute(
    onBack: () -> Unit,
    onNavigateCategories: () -> Unit,
    onCreateProduct: () -> Unit,
    onEditProduct: (String) -> Unit,
    viewModel: ProductListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProductListScreen(
        uiState = uiState,
        onBack = onBack,
        onNavigateCategories = onNavigateCategories,
        onCreateProduct = onCreateProduct,
        onEditProduct = onEditProduct,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSelectCategory = viewModel::onSelectCategory,
        onSelectAvailability = viewModel::onSelectAvailability,
        onToggleAvailability = viewModel::toggleProductAvailability,
        onRequestDelete = viewModel::requestSoftDelete,
        onDismissDelete = viewModel::dismissSoftDelete,
        onConfirmDelete = viewModel::confirmSoftDelete,
        onClearMessages = viewModel::clearMessages
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    uiState: ProductListUiState,
    onBack: () -> Unit,
    onNavigateCategories: () -> Unit,
    onCreateProduct: () -> Unit,
    onEditProduct: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectAvailability: (AvailabilityFilter) -> Unit,
    onToggleAvailability: (Product, Boolean) -> Unit,
    onRequestDelete: (Product) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onClearMessages: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val categoryNames = remember(uiState.categories) {
        uiState.categories.associate { it.categoryId to it.name }
    }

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
                title = { Text("Quản lý thực đơn") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateCategories) {
                        Icon(Icons.Default.Category, contentDescription = "Danh mục")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateProduct) {
                Icon(Icons.Default.Add, contentDescription = "Thêm món")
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
                placeholder = { Text("Tìm tên món...") },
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

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedCategoryId == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("Tất cả") }
                    )
                }
                items(uiState.categories, key = { it.categoryId }) { category ->
                    FilterChip(
                        selected = uiState.selectedCategoryId == category.categoryId,
                        onClick = { onSelectCategory(category.categoryId) },
                        label = { Text(category.name) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = uiState.availabilityFilter == AvailabilityFilter.ALL,
                    onClick = { onSelectAvailability(AvailabilityFilter.ALL) },
                    label = { Text("Tất cả") }
                )
                FilterChip(
                    selected = uiState.availabilityFilter == AvailabilityFilter.AVAILABLE_ONLY,
                    onClick = { onSelectAvailability(AvailabilityFilter.AVAILABLE_ONLY) },
                    label = { Text("Còn hàng") }
                )
                FilterChip(
                    selected = uiState.availabilityFilter == AvailabilityFilter.OUT_OF_STOCK_ONLY,
                    onClick = { onSelectAvailability(AvailabilityFilter.OUT_OF_STOCK_ONLY) },
                    label = { Text("Hết hàng") }
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${uiState.products.size} món",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    uiState.products.isEmpty() -> {
                        Text(
                            text = "Không có món nào phù hợp.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.products, key = { it.productId }) { product ->
                                ProductItemCard(
                                    product = product,
                                    categoryName = categoryNames[product.categoryId] ?: "Chưa phân loại",
                                    onToggleAvailability = { onToggleAvailability(product, it) },
                                    onEdit = { onEditProduct(product.productId) },
                                    onDelete = { onRequestDelete(product) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.deletingProduct?.let { product ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Xóa mềm món") },
            text = {
                Text("Món \"${product.name}\" sẽ được ẩn khỏi menu nhưng vẫn giữ nguyên trong hóa đơn cũ. Tiếp tục?")
            },
            confirmButton = {
                Button(onClick = onConfirmDelete, enabled = !uiState.isSubmitting) {
                    Text("Xóa món")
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
private fun ProductItemCard(
    product: Product,
    categoryName: String,
    onToggleAvailability: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = if (product.isAvailable) MintAvailable else ErrorRed
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (product.isAvailable) {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            } else {
                ErrorRed.copy(alpha = 0.35f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (product.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.LocalCafe,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.formatVnd(product.basePrice),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Switch(
                    checked = product.isAvailable,
                    onCheckedChange = onToggleAvailability
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (product.isAvailable) "Còn hàng" else "Hết hàng",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${product.sizes.size} size • ${product.toppings.size} topping • ${product.recipe.size} NL",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Sửa món",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Xóa mềm món",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductListScreenPreview() {
    CoffeeShopManagementSystemTheme {
        ProductListScreen(
            uiState = ProductListUiState(
                isLoading = false,
                products = listOf(
                    Product(
                        productId = "PROD001",
                        categoryId = "CAT001",
                        name = "Cà phê sữa đá",
                        basePrice = 30000.0,
                        isAvailable = true
                    )
                )
            ),
            onBack = {},
            onNavigateCategories = {},
            onCreateProduct = {},
            onEditProduct = {},
            onSearchQueryChange = {},
            onSelectCategory = {},
            onSelectAvailability = {},
            onToggleAvailability = { _, _ -> },
            onRequestDelete = {},
            onDismissDelete = {},
            onConfirmDelete = {},
            onClearMessages = {}
        )
    }
}
