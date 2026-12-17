package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.StockLogType
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.IngredientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StockAdjustUiState(
    val ingredient: Ingredient? = null,
    val selectedType: String = StockLogType.IMPORT,
    val amountText: String = "",
    val note: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val adjustSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class StockAdjustViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val ingredientRepository: IngredientRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private var ingredientId: String = savedStateHandle.get<String>("ingredientId") ?: ""

    private val _uiState = MutableStateFlow(StockAdjustUiState())
    val uiState: StateFlow<StockAdjustUiState> = _uiState.asStateFlow()

    init {
        if (ingredientId.isNotBlank()) {
            loadIngredient()
        }
    }

    fun initIngredient(id: String) {
        if (id.isBlank()) return
        if (id == ingredientId && _uiState.value.ingredient != null && !_uiState.value.adjustSuccess) return
        ingredientId = id
        _uiState.value = StockAdjustUiState(isLoading = true)
        loadIngredient()
    }

    private fun loadIngredient() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            ingredientRepository.getIngredientById(ingredientId)
                .onSuccess { ingredient ->
                    _uiState.update {
                        it.copy(
                            ingredient = ingredient,
                            isLoading = false,
                            errorMessage = if (ingredient == null) "Không tìm thấy nguyên liệu" else null
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Lỗi tải nguyên liệu")
                    }
                }
        }
    }

    fun onTypeSelect(type: String) {
        _uiState.update { it.copy(selectedType = type) }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amountText = value) }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun submitAdjustment() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val ingredient = state.ingredient ?: return
        val amount = state.amountText.toDoubleOrNull()

        if (amount == null || amount < 0.0) {
            _uiState.update { it.copy(errorMessage = "Số lượng phải là số >= 0") }
            return
        }
        if ((state.selectedType == StockLogType.IMPORT || state.selectedType == StockLogType.SPOILAGE) && amount <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Số lượng nhập / hủy phải > 0") }
            return
        }

        val actorId = firebaseAuth.currentUser?.uid ?: "local-staff"
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            ingredientRepository.adjustStock(
                ingredientId = ingredient.ingredientId,
                type = state.selectedType,
                amount = amount,
                note = state.note,
                actorId = actorId
            ).onSuccess {
                _uiState.update { it.copy(isSubmitting = false, adjustSuccess = true) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "Điều chỉnh kho thất bại"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
