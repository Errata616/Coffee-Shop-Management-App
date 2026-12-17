package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.PromotionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PromotionViewModel @Inject constructor(
    private val promotionRepository: PromotionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PromotionState())
    val uiState: StateFlow<PromotionState> = _uiState

    init {
        viewModelScope.launch {
            promotionRepository.observeActivePromotions().collect { list ->
                _uiState.value = _uiState.value.copy(promotions = list)
            }
        }
    }

    fun onCodeChange(code: String) {
        _uiState.value = _uiState.value.copy(testCode = code)
    }

    fun onSubTotalChange(total: String) {
        _uiState.value = _uiState.value.copy(testSubTotal = total)
    }

    fun validatePromotion() {
        val code = _uiState.value.testCode
        val subTotal = _uiState.value.testSubTotal.toDoubleOrNull() ?: 0.0

        viewModelScope.launch {
            val result = promotionRepository.validateAndCalculateDiscount(code, subTotal)
            if (result.isSuccess) {
                val data = result.getOrNull()
                if (data?.isValid == true) {
                    _uiState.value = _uiState.value.copy(testResult = "Hợp lệ! Giảm: ${data.discountAmount}")
                } else {
                    _uiState.value = _uiState.value.copy(testResult = "Không hợp lệ: ${data?.errorMessage}")
                }
            } else {
                _uiState.value = _uiState.value.copy(testResult = "Lỗi hệ thống")
            }
        }
    }

    fun addDummyPromotion() {
        viewModelScope.launch {
            val p = Promotion(
                code = "GIAM20K",
                title = "Giảm 20K cho đơn từ 100K",
                discountType = "FIXED",
                discountValue = 20000.0,
                minOrderValue = 100000.0,
                startDate = System.currentTimeMillis() - 86400000,
                endDate = System.currentTimeMillis() + 86400000,
                isActive = true
            )
            promotionRepository.savePromotion(p)
        }
    }
}

data class PromotionState(
    val promotions: List<Promotion> = emptyList(),
    val testCode: String = "",
    val testSubTotal: String = "",
    val testResult: String? = null
)
