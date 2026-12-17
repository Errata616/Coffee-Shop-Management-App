package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.order

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.utils.CurrencyFormatter
import com.example.coffeeshopmanagementsystem.core.utils.SeedData
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.CartRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.CategoryRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.ProductRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    categoryRepository: CategoryRepository? = null,
    productRepository: ProductRepository? = null,
    cartRepository: CartRepository? = null,
    tableName: String = "Bàn 01",
    onCartClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val observedCategories by categoryRepository?.observeActiveCategories()?.collectAsState(initial = SeedData.initialCategories)
        ?: remember { mutableStateOf(SeedData.initialCategories) }
    val observedProducts by productRepository?.observeAvailableProducts()?.collectAsState(initial = SeedData.initialProducts)
        ?: remember { mutableStateOf(SeedData.initialProducts) }
    val cartItems by cartRepository?.cartItems?.collectAsState() ?: remember { mutableStateOf(emptyList()) }

    val categories = if (observedCategories.isNotEmpty()) observedCategories else SeedData.initialCategories
    val products = if (observedProducts.isNotEmpty()) observedProducts else SeedData.initialProducts

    var selectedCategoryId by remember { mutableStateOf(categories.firstOrNull()?.categoryId ?: "") }
    
    val cartCount = cartItems.sumOf { it.quantity }
    val cartTotal = cartItems.sumOf { it.totalPrice }

    val filteredProducts = products.filter { it.categoryId == selectedCategoryId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gọi món - $tableName") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge { Text("$cartCount") }
                            }
                        }
                    ) {
                        IconButton(onClick = onCartClick) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Giỏ hàng")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Đã chọn: $cartCount món", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Tạm tính: ${CurrencyFormatter.formatVnd(cartTotal)}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }

                    Button(
                        onClick = onCartClick,
                        enabled = cartCount > 0
                    ) {
                        Text("Xem giỏ hàng")
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ScrollableTabRow(
                selectedTabIndex = categories.indexOfFirst { it.categoryId == selectedCategoryId }.coerceAtLeast(0),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { category ->
                    Tab(
                        selected = selectedCategoryId == category.categoryId,
                        onClick = { selectedCategoryId = category.categoryId },
                        text = { Text(category.name) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProducts) { product ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = product.name, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = CurrencyFormatter.formatVnd(product.basePrice),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Button(
                                onClick = {
                                    cartRepository?.addItem(product)
                                }
                            ) {
                                Text("Thêm")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderScreenPreview() {
    CoffeeShopManagementSystemTheme {
        OrderScreen()
    }
}
