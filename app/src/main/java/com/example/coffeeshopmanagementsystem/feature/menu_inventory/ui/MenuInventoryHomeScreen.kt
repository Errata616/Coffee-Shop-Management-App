package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuInventoryHomeScreen(
    onOpenCategories: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenIngredients: () -> Unit,
    onOpenStockLogs: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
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
