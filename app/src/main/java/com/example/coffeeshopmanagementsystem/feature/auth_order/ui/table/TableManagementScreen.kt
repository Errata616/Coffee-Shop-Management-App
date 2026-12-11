package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.table

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.utils.SeedData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableManagementScreen() {
    var tables by remember { mutableStateOf(SeedData.initialTables) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý danh sách bàn") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Add table dialog */ }) {
                Icon(Icons.Default.Add, contentDescription = "Thêm bàn mới")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tables) { table ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = table.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = "Khu vực: ${table.areaName} | Sức chứa: ${table.capacity} khách", style = MaterialTheme.typography.bodySmall)
                            Text(text = "Trạng thái: ${table.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }

                        IconButton(onClick = {
                            tables = tables.filter { it.tableId != table.tableId }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa bàn", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
