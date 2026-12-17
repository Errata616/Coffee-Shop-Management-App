package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.ShiftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpenShiftViewModel @Inject constructor(
    private val shiftRepository: ShiftRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OpenShiftState())
    val uiState: StateFlow<OpenShiftState> = _uiState

    fun onOpeningCashChange(cash: String) {
        _uiState.value = _uiState.value.copy(openingCash = cash)
    }

    fun onNoteChange(note: String) {
        _uiState.value = _uiState.value.copy(note = note)
    }

    fun openShift(staffId: String, staffName: String) {
        val cash = _uiState.value.openingCash.toDoubleOrNull()
        if (cash == null || cash < 0) {
            _uiState.value = _uiState.value.copy(errorMessage = "Số tiền không hợp lệ")
            return
        }
        _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
        viewModelScope.launch {
            val result = shiftRepository.openShift(staffId, staffName, cash, _uiState.value.note)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isSubmitting = false, isSuccess = true)
            } else {
                _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = result.exceptionOrNull()?.message ?: "Lỗi mở ca")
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
