package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Notification
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationState())
    val uiState: StateFlow<NotificationState> = _uiState

    fun loadNotifications(role: String) {
        viewModelScope.launch {
            notificationRepository.observeNotifications(role).collect { list ->
                _uiState.value = _uiState.value.copy(notifications = list)
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun onMessageChange(message: String) {
        _uiState.value = _uiState.value.copy(message = message)
    }

    fun sendAdminNotice() {
        val title = _uiState.value.title
        val msg = _uiState.value.message
        if (title.isBlank() || msg.isBlank()) return

        _uiState.value = _uiState.value.copy(isSubmitting = true)
        viewModelScope.launch {
            notificationRepository.sendNotification(
                targetRole = "ALL",
                type = "ADMIN_NOTICE",
                title = title,
                message = msg
            )
            _uiState.value = _uiState.value.copy(isSubmitting = false, title = "", message = "")
        }
    }
}

data class NotificationState(
    val notifications: List<Notification> = emptyList(),
    val title: String = "",
    val message: String = "",
    val isSubmitting: Boolean = false
)
