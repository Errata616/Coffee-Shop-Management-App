package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.ShiftRepository
import com.example.coffeeshopmanagementsystem.core.model.Shift
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CloseShiftViewModel @Inject constructor(
    private val shiftRepository: ShiftRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CloseShiftState())
    val uiState: StateFlow<CloseShiftState> = _uiState

    fun loadActiveShift(staffId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val shiftId = shiftRepository.getActiveShiftId(staffId)
            if (shiftId != null) {
                val result = shiftRepository.getShiftDetails(shiftId)
                if (result.isSuccess) {
                    _uiState.value = _uiState.value.copy(isLoading = false, shift = result.getOrNull())
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Không tải được ca")
                }
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Không có ca đang mở")
            }
        }
    }

    fun onActualCashChange(cash: String) {
        _uiState.value = _uiState.value.copy(actualCash = cash)
    }

    fun closeShift() {
        val shift = _uiState.value.shift ?: return
        val cash = _uiState.value.actualCash.toDoubleOrNull()
        if (cash == null || cash < 0) {
            _uiState.value = _uiState.value.copy(errorMessage = "Số tiền không hợp lệ")
            return
        }
        _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
        viewModelScope.launch {
            val result = shiftRepository.closeShift(shift.shiftId, cash)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isSubmitting = false, isSuccess = true)
            } else {
                _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = result.exceptionOrNull()?.message ?: "Lỗi chốt ca")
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
