package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Shift
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.ShiftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CloseShiftViewModel @Inject constructor(
    private val shiftRepository: ShiftRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CloseShiftState())
    val uiState: StateFlow<CloseShiftState> = _uiState.asStateFlow()

    fun loadActiveShift(staffId: String) {
        if (staffId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    shift = null,
                    isSuccess = false,
                    errorMessage = "Không xác định được tài khoản nhân viên"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    isSuccess = false,
                    actualCash = ""
                )
            }
            val shiftId = shiftRepository.getActiveShiftId(staffId)
            if (shiftId != null) {
                val result = shiftRepository.getShiftDetails(shiftId)
                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            shift = result.getOrNull(),
                            errorMessage = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            shift = null,
                            errorMessage = result.exceptionOrNull()?.message ?: "Không tải được thông tin ca"
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        shift = null,
                        errorMessage = "Hiện không có ca làm việc nào đang mở"
                    )
                }
            }
        }
    }

    fun onActualCashChange(cash: String) {
        _uiState.update { it.copy(actualCash = cash, errorMessage = null) }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    fun closeShift() {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        val shift = currentState.shift ?: return
        val cash = currentState.actualCash.trim().toDoubleOrNull()
        if (cash == null || cash < 0.0) {
            _uiState.update { it.copy(errorMessage = "Số tiền thực tế không hợp lệ") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val result = shiftRepository.closeShift(shift.shiftId, cash)
            if (result.isSuccess) {
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Lỗi chốt ca làm việc"
                    )
                }
            }
        }
    }
}

data class CloseShiftState(
    val isLoading: Boolean = false,
    val shift: Shift? = null,
    val actualCash: String = "",
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)
