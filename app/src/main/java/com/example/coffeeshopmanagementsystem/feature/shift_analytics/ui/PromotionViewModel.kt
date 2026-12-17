package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.example.coffeeshopmanagementsystem.core.utils.CurrencyFormatter
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.PromotionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PromotionViewModel @Inject constructor(
    private val promotionRepository: PromotionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PromotionState())
    val uiState: StateFlow<PromotionState> = _uiState.asStateFlow()

    init {
        observePromotions()
    }

    private fun observePromotions() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            promotionRepository.observeActivePromotions()
                .catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Không tải được danh sách khuyến mãi"
                        )
                    }
                }
                .collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            promotions = list,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun onCodeChange(code: String) {
        _uiState.update { it.copy(testCode = code, testResult = null) }
    }

    fun onSubTotalChange(total: String) {
        _uiState.update { it.copy(testSubTotal = total, testResult = null) }
    }

    fun onNewCodeChange(code: String) {
        _uiState.update { it.copy(newCode = code, errorMessage = null, actionMessage = null) }
    }

    fun onNewTitleChange(title: String) {
        _uiState.update { it.copy(newTitle = title, errorMessage = null, actionMessage = null) }
    }

    fun onNewDiscountTypeChange(type: String) {
        _uiState.update { it.copy(newDiscountType = type, errorMessage = null, actionMessage = null) }
    }

    fun onNewDiscountValueChange(value: String) {
        _uiState.update { it.copy(newDiscountValue = value, errorMessage = null, actionMessage = null) }
    }

    fun onNewMinOrderValueChange(value: String) {
        _uiState.update { it.copy(newMinOrderValue = value, errorMessage = null, actionMessage = null) }
    }

    fun onNewMaxDiscountChange(value: String) {
        _uiState.update { it.copy(newMaxDiscount = value, errorMessage = null, actionMessage = null) }
    }

    fun onNewDurationDaysChange(days: String) {
        _uiState.update { it.copy(newDurationDays = days, errorMessage = null, actionMessage = null) }
    }

    fun validatePromotion() {
        val currentState = _uiState.value
        if (currentState.isValidating) return

        val code = currentState.testCode.trim()
        if (code.isEmpty()) {
            _uiState.update { it.copy(testResult = "Vui lòng nhập mã khuyến mãi cần kiểm tra") }
            return
        }

        val subTotal = currentState.testSubTotal.trim().toDoubleOrNull()
        if (subTotal == null || subTotal < 0.0) {
            _uiState.update { it.copy(testResult = "Tổng tiền đơn hàng không hợp lệ") }
            return
        }

        _uiState.update { it.copy(isValidating = true, testResult = null) }
        viewModelScope.launch {
            val result = promotionRepository.validateAndCalculateDiscount(code, subTotal)
            if (result.isSuccess) {
                val data = result.getOrNull()
                if (data?.isValid == true) {
                    val formattedDiscount = CurrencyFormatter.formatVnd(data.discountAmount)
                    _uiState.update {
                        it.copy(
                            isValidating = false,
                            testResult = "Hợp lệ (${data.promotionCode})! Giảm: $formattedDiscount"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isValidating = false,
                            testResult = "Không hợp lệ: ${data?.errorMessage ?: "Mã không áp dụng được"}"
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        isValidating = false,
                        testResult = "Lỗi hệ thống: ${result.exceptionOrNull()?.message ?: "Không thể kiểm tra mã"}"
                    )
                }
            }
        }
    }

    fun createPromotion() {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        val code = currentState.newCode.trim().uppercase()
        val title = currentState.newTitle.trim()
        val discountValue = currentState.newDiscountValue.trim().toDoubleOrNull()
        val minOrderValue = currentState.newMinOrderValue.trim().ifEmpty { "0" }.toDoubleOrNull()
        val maxDiscount = currentState.newMaxDiscount.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
        val durationDays = currentState.newDurationDays.trim().ifEmpty { "7" }.toLongOrNull()

        if (code.isEmpty() || title.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập mã và tiêu đề khuyến mãi") }
            return
        }
        if (discountValue == null || discountValue < 0.0) {
            _uiState.update { it.copy(errorMessage = "Giá trị giảm giá không hợp lệ") }
            return
        }
        if (currentState.newDiscountType == "PERCENT" && discountValue > 100.0) {
            _uiState.update { it.copy(errorMessage = "Phần trăm giảm giá phải từ 0 đến 100") }
            return
        }
        if (minOrderValue == null || minOrderValue < 0.0) {
            _uiState.update { it.copy(errorMessage = "Đơn tối thiểu không hợp lệ") }
            return
        }
        if (currentState.newMaxDiscount.isNotBlank() && (maxDiscount == null || maxDiscount < 0.0)) {
            _uiState.update { it.copy(errorMessage = "Mức giảm tối đa không hợp lệ") }
            return
        }
        if (durationDays == null || durationDays <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số ngày hiệu lực phải lớn hơn 0") }
            return
        }

        val now = System.currentTimeMillis()
        val promotion = Promotion(
            code = code,
            title = title,
            discountType = currentState.newDiscountType,
            discountValue = discountValue,
            minOrderValue = minOrderValue,
            maxDiscountAmount = if (currentState.newDiscountType == "PERCENT") maxDiscount else null,
            startDate = now,
            endDate = now + durationDays * 86_400_000L,
            isActive = true
        )

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionMessage = null) }
        viewModelScope.launch {
            val result = promotionRepository.savePromotion(promotion)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        newCode = "",
                        newTitle = "",
                        newDiscountValue = "",
                        newMinOrderValue = "",
                        newMaxDiscount = "",
                        newDurationDays = "7",
                        actionMessage = "Đã tạo mã khuyến mãi $code"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể lưu khuyến mãi"
                    )
                }
            }
        }
    }

    fun addDummyPromotion() {
        if (_uiState.value.isSubmitting) return

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionMessage = null) }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val p = Promotion(
                code = "GIAM20K",
                title = "Giảm 20K cho đơn từ 100K",
                discountType = "FIXED",
                discountValue = 20000.0,
                minOrderValue = 100000.0,
                startDate = now - 86_400_000L,
                endDate = now + 7L * 86_400_000L,
                isActive = true
            )
            val result = promotionRepository.savePromotion(p)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        actionMessage = "Đã thêm khuyến mãi mẫu GIAM20K"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể thêm khuyến mãi mẫu"
                    )
                }
            }
        }
    }

    fun deactivatePromotion(promotionId: String) {
        if (_uiState.value.isSubmitting) return

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionMessage = null) }
        viewModelScope.launch {
            val result = promotionRepository.setPromotionActive(promotionId, false)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        actionMessage = "Đã ngừng áp dụng mã khuyến mãi"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể cập nhật trạng thái khuyến mãi"
                    )
                }
            }
        }
    }
}

data class PromotionState(
    val isLoading: Boolean = false,
    val promotions: List<Promotion> = emptyList(),
    val testCode: String = "",
    val testSubTotal: String = "",
    val testResult: String? = null,
    val isValidating: Boolean = false,
    val newCode: String = "",
    val newTitle: String = "",
    val newDiscountType: String = "FIXED",
    val newDiscountValue: String = "",
    val newMinOrderValue: String = "",
    val newMaxDiscount: String = "",
    val newDurationDays: String = "7",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)
