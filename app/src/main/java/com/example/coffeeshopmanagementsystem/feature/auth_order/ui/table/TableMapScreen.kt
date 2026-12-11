package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.table

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.model.Table
import com.example.coffeeshopmanagementsystem.core.utils.SeedData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableMapScreen(
    onTableClick: (Table) -> Unit = {},
    onManageTablesClick: () -> Unit = {}
) {
    val tables = SeedData.initialTables
    var selectedTab by remember { mutableStateOf("Tất cả") }
    val areas = listOf("Tất cả", "Tầng 1", "Tầng 2", "Sân vườn")

    val filteredTables = if (selectedTab == "Tất cả") tables else tables.filter { it.areaName == selectedTab }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sơ đồ bàn quán cà phê") },
                actions = {
                    IconButton(onClick = onManageTablesClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Quản lý bàn")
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
                            .height(120.dp)
                            .clickable { onTableClick(table) },
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = table.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
    }
}
