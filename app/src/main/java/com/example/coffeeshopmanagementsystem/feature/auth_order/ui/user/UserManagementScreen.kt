package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.utils.SeedData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen() {
    var users by remember { mutableStateOf(SeedData.initialUsers) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý nhân sự & Phân quyền") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Add user dialog */ }) {
                Icon(Icons.Default.Add, contentDescription = "Thêm nhân viên")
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
            items(users) { user ->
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Column {
                                Text(text = user.fullName, style = MaterialTheme.typography.titleMedium)
                                Text(text = "Vai trò: ${user.role} | SĐT: ${user.phone}", style = MaterialTheme.typography.bodySmall)
                                Text(text = user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }

                        Switch(
                            checked = user.isActive,
                            onCheckedChange = { newState ->
                                users = users.map {
                                    if (it.uid == user.uid) it.copy(isActive = newState) else it
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
