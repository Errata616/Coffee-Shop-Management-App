package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.table

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
fun TableManagementScreen(
    tableRepository: TableRepository? = null,
    onBackClick: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val observedTables by tableRepository?.observeTables()?.collectAsState(initial = SeedData.initialTables)
        ?: remember { mutableStateOf(SeedData.initialTables) }
    var localTables by remember { mutableStateOf<List<Table>?>(null) }
    val tables = localTables ?: if (observedTables.isNotEmpty()) observedTables else SeedData.initialTables
    var showAddTableDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý danh sách bàn") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddTableDialog = true }) {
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
                            val targetId = table.tableId
                            val updated = tables.filter { it.tableId != targetId }
                            localTables = updated
                            coroutineScope.launch {
                                tableRepository?.deleteTable(targetId)
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa bàn", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        if (showAddTableDialog) {
            var tableName by remember { mutableStateOf("") }
            var areaName by remember { mutableStateOf("Tầng 1") }
            var capacityStr by remember { mutableStateOf("4") }
            var errorMsg by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { showAddTableDialog = false },
                title = { Text("Thêm bàn mới") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = tableName,
                            onValueChange = { tableName = it; errorMsg = null },
                            label = { Text("Tên bàn (VD: Bàn 05) *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text("Khu vực:", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Tầng 1", "Tầng 2", "Sân vườn").forEach { area ->
                                FilterChip(
                                    selected = areaName == area,
                                    onClick = { areaName = area },
                                    label = { Text(area) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = capacityStr,
                            onValueChange = { capacityStr = it; errorMsg = null },
                            label = { Text("Sức chứa (số khách) *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (errorMsg != null) {
                            Text(
                                text = errorMsg!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (tableName.isBlank()) {
                                errorMsg = "Vui lòng nhập tên bàn!"
                                return@Button
                            }
                            val cap = capacityStr.toIntOrNull() ?: 4
                            val newTable = Table(
                                tableId = "table_${System.currentTimeMillis()}",
                                name = tableName.trim(),
                                areaName = areaName,
                                capacity = cap,
                                status = "AVAILABLE"
                            )
                            localTables = tables + newTable
                            coroutineScope.launch {
                                tableRepository?.saveTable(newTable)
                            }
                            showAddTableDialog = false
                        }
                    ) {
                        Text("Thêm")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddTableDialog = false }) {
                        Text("Hủy")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TableManagementScreenPreview() {
    CoffeeShopManagementSystemTheme {
        TableManagementScreen()
    }
}
