package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.core.model.Notification
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel,
    role: String,
    onBackClick: () -> Unit = {}
) {
    val state = viewModel.uiState.collectAsState().value

    LaunchedEffect(role) {
        viewModel.loadNotifications(role)
    }

    NotificationContent(
        state = state,
        role = role,
        onTitleChange = viewModel::onTitleChange,
        onMessageChange = viewModel::onMessageChange,
        onSendNotice = viewModel::sendAdminNotice,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationContent(
    state: NotificationState,
    role: String,
    onTitleChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSendNotice: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thông báo nội bộ") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            if (role == "ADMIN") {
                Text("Tạo thông báo nội bộ", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.title,
                    onValueChange = onTitleChange,
                    label = { Text("Tiêu đề") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.message,
                    onValueChange = onMessageChange,
                    label = { Text("Nội dung") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = onSendNotice,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text(if (state.isSubmitting) "Đang gửi..." else "Gửi")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text("Danh sách thông báo:", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(state.notifications) { notif ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(notif.title, style = MaterialTheme.typography.titleSmall)
                            Text(notif.message, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationScreenPreview() {
    CoffeeShopManagementSystemTheme {
        NotificationContent(
            state = NotificationState(
                notifications = listOf(
                    Notification(
                        notificationId = "1",
                        title = "Họp giao ca",
                        message = "Tất cả nhân viên họp lúc 17h00"
                    )
                )
            ),
            role = "ADMIN",
            onTitleChange = {},
            onMessageChange = {},
            onSendNotice = {}
        )
    }
}