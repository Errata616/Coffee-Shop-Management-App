package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Notification
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationState())
    val uiState: StateFlow<NotificationState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    fun loadNotifications(role: String) {
        observeJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        observeJob = viewModelScope.launch {
            notificationRepository.observeNotifications(role)
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Không tải được danh sách thông báo"
                        )
                    }
                }
                .collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            notifications = list,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, errorMessage = null, successMessage = null) }
    }

    fun onMessageChange(message: String) {
        _uiState.update { it.copy(message = message, errorMessage = null, successMessage = null) }
    }

    fun onTargetRoleChange(targetRole: String) {
        _uiState.update { it.copy(targetRole = targetRole, errorMessage = null, successMessage = null) }
    }

    fun sendAdminNotice() {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        val title = currentState.title.trim()
        val msg = currentState.message.trim()
        if (title.isBlank() || msg.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ tiêu đề và nội dung") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
        viewModelScope.launch {
            val result = notificationRepository.sendNotification(
                targetRole = currentState.targetRole,
                type = "ADMIN_NOTICE",
                title = title,
                message = msg
            )
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        title = "",
                        message = "",
                        successMessage = "Đã gửi thông báo thành công"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể gửi thông báo"
                    )
                }
            }
        }
    }
}

data class NotificationState(
    val isLoading: Boolean = false,
    val notifications: List<Notification> = emptyList(),
    val title: String = "",
    val message: String = "",
    val targetRole: String = "ALL",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
