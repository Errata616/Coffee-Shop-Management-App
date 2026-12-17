package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.model.User
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.utils.SeedData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    onBackClick: () -> Unit = {}
) {
    var users by remember { mutableStateOf(SeedData.initialUsers) }
    var showAddUserDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý nhân sự & Phân quyền") },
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
            FloatingActionButton(onClick = { showAddUserDialog = true }) {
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

        if (showAddUserDialog) {
            var newName by remember { mutableStateOf("") }
            var newEmail by remember { mutableStateOf("") }
            var newPhone by remember { mutableStateOf("") }
            var newPassword by remember { mutableStateOf("") }
            var newRole by remember { mutableStateOf("STAFF") }
            var errorMsg by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { showAddUserDialog = false },
                title = { Text("Thêm nhân viên mới") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it; errorMsg = null },
                            label = { Text("Họ và tên *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = newEmail,
                            onValueChange = { newEmail = it; errorMsg = null },
                            label = { Text("Email *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = newPhone,
                            onValueChange = { newPhone = it; errorMsg = null },
                            label = { Text("Số điện thoại *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it; errorMsg = null },
                            label = { Text("Mật khẩu *") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )

                        Text("Vai trò:", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("STAFF" to "Staff", "BARISTA" to "Pha chế", "ADMIN" to "Admin").forEach { (roleKey, roleLabel) ->
                                FilterChip(
                                    selected = newRole == roleKey,
                                    onClick = { newRole = roleKey },
                                    label = { Text(roleLabel) }
                                )
                            }
                        }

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
                            if (newName.isBlank() || newEmail.isBlank() || newPhone.isBlank() || newPassword.isBlank()) {
                                errorMsg = "Vui lòng nhập đầy đủ tên, email, sđt và mật khẩu!"
                                return@Button
                            }
                            if (newPassword.length < 6) {
                                errorMsg = "Mật khẩu phải từ 6 ký tự trở lên!"
                                return@Button
                            }
                            val createdUser = User(
                                uid = "user_${System.currentTimeMillis()}",
                                fullName = newName.trim(),
                                email = newEmail.trim(),
                                phone = newPhone.trim(),
                                role = newRole,
                                isActive = true,
                                createdAt = System.currentTimeMillis()
                            )
                            users = users + createdUser
                            showAddUserDialog = false
                        }
                    ) {
                        Text("Thêm")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddUserDialog = false }) {
                        Text("Hủy")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserManagementScreenPreview() {
    CoffeeShopManagementSystemTheme {
        UserManagementScreen()
    }
}
