package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@Composable
fun MenuInventoryHomeRoute(
    onOpenCategories: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenIngredients: () -> Unit,
    onOpenStockLogs: () -> Unit,
    onBackClick: () -> Unit = {},
    viewModel: MenuInventoryHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MenuInventoryHomeScreen(
        onOpenCategories = onOpenCategories,
        onOpenProducts = onOpenProducts,
        onOpenIngredients = onOpenIngredients,
        onOpenStockLogs = onOpenStockLogs,
        onBackClick = onBackClick,
        isSeeding = uiState.isSeeding,
        seedMessage = uiState.message,
        onSeedSampleData = viewModel::seedSampleData,
        onClearMessage = viewModel::clearMessage
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuInventoryHomeScreen(
    onOpenCategories: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenIngredients: () -> Unit,
    onOpenStockLogs: () -> Unit,
    onBackClick: () -> Unit = {},
    isSeeding: Boolean = false,
    seedMessage: String? = null,
    onSeedSampleData: () -> Unit = {},
    onClearMessage: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(seedMessage) {
        seedMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Coffee Shop — Menu & Kho") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Quản lý Menu & Kho nguyên liệu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Thiết lập danh mục, món, công thức trừ kho và theo dõi tồn kho theo thời gian thực.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            HubCard(
                title = "Quản lý danh mục",
                subtitle = "Thêm, sửa, sắp xếp thứ tự và bật/tắt hiển thị danh mục",
                icon = Icons.Default.Category,
                onClick = onOpenCategories
            )
            HubCard(
                title = "Quản lý thực đơn",
                subtitle = "Món, giá gốc, size, topping, công thức trừ kho và xóa mềm",
                icon = Icons.Default.RestaurantMenu,
                onClick = onOpenProducts
            )
            HubCard(
                title = "Kho nguyên liệu",
                subtitle = "Theo dõi tồn kho, cảnh báo sắp hết, nhập kho và kiểm kê",
                icon = Icons.Default.Inventory2,
                onClick = onOpenIngredients
            )
            HubCard(
                title = "Lịch sử biến động kho",
                subtitle = "Theo dõi nhập kho, trừ theo đơn hàng, kiểm kê và hư hỏng",
                icon = Icons.Default.History,
                onClick = onOpenStockLogs
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onSeedSampleData,
                enabled = !isSeeding,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSeeding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isSeeding) "Đang nạp dữ liệu mẫu..." else "Nạp dữ liệu mẫu (Menu & Kho)")
            }
        }
    }
}

@Composable
private fun HubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuInventoryHomeScreenPreview() {
    CoffeeShopManagementSystemTheme {
        MenuInventoryHomeScreen(
            onOpenCategories = {},
            onOpenProducts = {},
            onOpenIngredients = {},
            onOpenStockLogs = {}
        )
    }
}
