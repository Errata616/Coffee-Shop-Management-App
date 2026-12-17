package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.table

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.model.Table
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.utils.SeedData
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.TableRepository

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableMapScreen(
    tableRepository: TableRepository? = null,
    userRole: String = "STAFF",
    userFullName: String = "Nhân viên",
    onTableClick: (Table) -> Unit = {},
    onManageTablesClick: () -> Unit = {},
    onMenuInventoryClick: () -> Unit = {},
    onKitchenClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onUsersClick: () -> Unit = {},
    onPromotionsClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onPaymentHistoryClick: () -> Unit = {},
    onShiftClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val observedTables by tableRepository?.observeTables()?.collectAsState(initial = SeedData.initialTables)
        ?: remember { mutableStateOf(SeedData.initialTables) }
    val tables = if (observedTables.isNotEmpty()) observedTables else SeedData.initialTables
    var selectedTab by remember { mutableStateOf("Tất cả") }
    val areas = listOf("Tất cả", "Tầng 1", "Tầng 2", "Sân vườn")
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedTableForAction by remember { mutableStateOf<Table?>(null) }

    val isAdmin = userRole.uppercase() == "ADMIN"
    val filteredTables = if (selectedTab == "Tất cả") tables else tables.filter { it.areaName == selectedTab }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Sơ đồ bàn CafePOS")
                        Text(
                            text = "$userFullName (${if (isAdmin) "Quản lý / Admin" else "Nhân viên / Staff"})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu quản lý")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        // All users can access Kitchen & Orders
                        DropdownMenuItem(
                            text = { Text("Khu vực Pha chế (Kitchen)") },
                            onClick = { menuExpanded = false; onKitchenClick() },
                            leadingIcon = { Icon(Icons.Default.LocalDining, contentDescription = null) }
                        )

                        DropdownMenuItem(
                            text = { Text("Lịch sử Thanh toán") },
                            onClick = { menuExpanded = false; onPaymentHistoryClick() },
                            leadingIcon = { Icon(Icons.Default.History, contentDescription = null) }
                        )

                        DropdownMenuItem(
                            text = { Text("Thông báo nội bộ") },
                            onClick = { menuExpanded = false; onNotificationsClick() },
                            leadingIcon = { Icon(Icons.Default.Notifications, contentDescription = null) }
                        )

                        DropdownMenuItem(
                            text = { Text("Quản lý Ca làm việc") },
                            onClick = { menuExpanded = false; onShiftClick() },
                            leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) }
                        )

                        // Admin-only menu items
                        if (isAdmin) {
                            HorizontalDivider()

                            DropdownMenuItem(
                                text = { Text("Quản lý Bàn [Admin]") },
                                onClick = { menuExpanded = false; onManageTablesClick() },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Menu & Kho [Admin]") },
                                onClick = { menuExpanded = false; onMenuInventoryClick() },
                                leadingIcon = { Icon(Icons.Default.RestaurantMenu, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Thống kê Doanh thu [Admin]") },
                                onClick = { menuExpanded = false; onDashboardClick() },
                                leadingIcon = { Icon(Icons.Default.BarChart, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Quản lý Nhân sự [Admin]") },
                                onClick = { menuExpanded = false; onUsersClick() },
                                leadingIcon = { Icon(Icons.Default.People, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Quản lý Khuyến mãi [Admin]") },
                                onClick = { menuExpanded = false; onPromotionsClick() },
                                leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = null) }
                            )
                        }

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = { Text("Đăng xuất", color = MaterialTheme.colorScheme.error) },
                            onClick = { menuExpanded = false; onLogoutClick() },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Role Status Banner
            Surface(
                color = if (isAdmin) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quyền hiện tại: ${if (isAdmin) "QUẢN LÝ (ADMIN)" else "NHÂN VIÊN (STAFF)"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isAdmin) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onLogoutClick) {
                        Text("Đổi tài khoản")
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = areas.indexOf(selectedTab),
                modifier = Modifier.fillMaxWidth()
            ) {
                areas.forEach { area ->
                    Tab(
                        selected = selectedTab == area,
                        onClick = { selectedTab = area },
                        text = { Text(area) }
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredTables) { table ->
                    val cardColor = when (table.status) {
                        "OCCUPIED" -> MaterialTheme.colorScheme.errorContainer
                        "PAYMENT_PENDING" -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(135.dp)
                            .clickable { selectedTableForAction = table },
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = table.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = if (table.status == "AVAILABLE") "👉 Đang trống" else "👉 Đang phục vụ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (table.status == "AVAILABLE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }

                            Column {
                                Text(
                                    text = "Khu: ${table.areaName}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = when (table.status) {
                                        "OCCUPIED" -> "Đang phục vụ"
                                        "PAYMENT_PENDING" -> "Chờ thanh toán"
                                        else -> "Trống"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when (table.status) {
                                        "OCCUPIED" -> MaterialTheme.colorScheme.error
                                        "PAYMENT_PENDING" -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selectedTableForAction != null) {
            val table = selectedTableForAction!!
            val isAvailable = table.status == "AVAILABLE"

            AlertDialog(
                onDismissRequest = { selectedTableForAction = null },
                title = { Text("Quản lý ${table.name} (${table.areaName})") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Trạng thái hiện tại: ${if (isAvailable) "Trống (Available)" else "Đang phục vụ (Occupied)"}")

                        Button(
                            onClick = {
                                val newStatus = if (isAvailable) "OCCUPIED" else "AVAILABLE"
                                coroutineScope.launch {
                                    tableRepository?.updateTableStatus(table.tableId, newStatus, null)
                                }
                                selectedTableForAction = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAvailable) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (isAvailable) "Chuyển sang: Đang phục vụ" else "Chuyển sang: Trống")
                        }

                        Button(
                            onClick = {
                                selectedTableForAction = null
                                onTableClick(table)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Gọi món / Lên đơn")
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { selectedTableForAction = null }) {
                        Text("Đóng")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TableMapScreenPreview() {
    CoffeeShopManagementSystemTheme {
        TableMapScreen()
    }
}
