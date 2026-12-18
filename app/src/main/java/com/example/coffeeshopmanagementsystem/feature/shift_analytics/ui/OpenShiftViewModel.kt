package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.ShiftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpenShiftViewModel @Inject constructor(
    private val shiftRepository: ShiftRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OpenShiftState())
    val uiState: StateFlow<OpenShiftState> = _uiState.asStateFlow()

    fun onOpeningCashChange(cash: String) {
        _uiState.update { it.copy(openingCash = cash, errorMessage = null) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note, errorMessage = null) }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    fun openShift(staffId: String, staffName: String) {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        if (staffId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Không xác định được tài khoản nhân viên") }
            return
        }

        val cash = currentState.openingCash.trim().toDoubleOrNull()
        if (cash == null || cash < 0.0) {
            _uiState.update { it.copy(errorMessage = "Số tiền đầu ca không hợp lệ") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val result = shiftRepository.openShift(
                staffId = staffId,
                staffName = staffName,
                openingCash = cash,
                note = currentState.note
            )
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isSuccess = true,
                        openingCash = "",
                        note = ""
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Lỗi mở ca làm việc"
                    )
                }
            }
        }
    }
}

data class OpenShiftState(
    val openingCash: String = "",
    val note: String = "",
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)
