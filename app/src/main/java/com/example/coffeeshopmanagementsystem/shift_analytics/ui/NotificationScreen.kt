package com.example.coffeeshopmanagementsystem.shift_analytics.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel,
    role: String
) {
    val state = viewModel.uiState.collectAsState().value

    LaunchedEffect(role) {
        viewModel.loadNotifications(role)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Thông báo", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (role == "ADMIN") {
            Text("Tạo thông báo nội bộ", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.title,
                onValueChange = { viewModel.onTitleChange(it) },
                label = { Text("Tiêu đề") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.message,
                onValueChange = { viewModel.onMessageChange(it) },
                label = { Text("Nội dung") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.sendAdminNotice() },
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
