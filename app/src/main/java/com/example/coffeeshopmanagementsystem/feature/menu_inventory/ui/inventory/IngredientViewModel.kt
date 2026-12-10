package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.IngredientRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.domain.RecipeStockCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class IngredientUiState(
    val ingredients: List<Ingredient> = emptyList(),
    val searchQuery: String = "",
    val onlyLowStock: Boolean = false,
    val lowStockCount: Int = 0,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val editingIngredient: Ingredient? = null,
    val showEditDialog: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class IngredientViewModel @Inject constructor(
    private val ingredientRepository: IngredientRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private data class FilterAndDialogState(
        val searchQuery: String = "",
        val onlyLowStock: Boolean = false,
        val isSubmitting: Boolean = false,
        val editingIngredient: Ingredient? = null,
        val showEditDialog: Boolean = false,
        val errorMessage: String? = null,
        val successMessage: String? = null
    )

    private val localState = MutableStateFlow(FilterAndDialogState())

    val uiState: StateFlow<IngredientUiState> = combine(
        ingredientRepository.observeIngredients(),
        localState
    ) { allIngredients, local ->
        val lowCount = allIngredients.count { RecipeStockCalculator.isLowStock(it) }
        val filtered = allIngredients.filter { ing ->
            val matchesQuery = local.searchQuery.isBlank() ||
                ing.name.contains(local.searchQuery.trim(), ignoreCase = true)
            val matchesLowStock = !local.onlyLowStock || RecipeStockCalculator.isLowStock(ing)
            matchesQuery && matchesLowStock
        }
        IngredientUiState(
            ingredients = filtered,
            searchQuery = local.searchQuery,
            onlyLowStock = local.onlyLowStock,
            lowStockCount = lowCount,
            isLoading = false,
            isSubmitting = local.isSubmitting,
            editingIngredient = local.editingIngredient,
            showEditDialog = local.showEditDialog,
            errorMessage = local.errorMessage,
            successMessage = local.successMessage
        )
    }.catch { e ->
        emit(
            IngredientUiState(
                isLoading = false,
                errorMessage = e.message ?: "Không thể tải danh sách nguyên liệu"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = IngredientUiState()
    )

    fun onSearchQueryChange(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun onToggleOnlyLowStock(onlyLow: Boolean) {
        localState.update { it.copy(onlyLowStock = onlyLow) }
    }

    fun openAddDialog() {
        localState.update {
            it.copy(
                editingIngredient = Ingredient(unit = "g"),
                showEditDialog = true
            )
        }
    }

    fun openEditDialog(ingredient: Ingredient) {
        localState.update {
            it.copy(
                editingIngredient = ingredient,
                showEditDialog = true
            )
        }
    }

    fun dismissEditDialog() {
        localState.update { it.copy(editingIngredient = null, showEditDialog = false) }
    }

    fun saveIngredient(name: String, unit: String, stockText: String, thresholdText: String) {
        if (localState.value.isSubmitting) return

        val stock = stockText.toDoubleOrNull()
        val threshold = thresholdText.toDoubleOrNull()

        if (name.isBlank() || unit.isBlank()) {
            localState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ tên và đơn vị tính") }
            return
        }
        if (stock == null || stock < 0.0) {
            localState.update { it.copy(errorMessage = "Số lượng tồn kho phải >= 0") }
            return
        }
        if (threshold == null || threshold < 0.0) {
            localState.update { it.copy(errorMessage = "Ngưỡng cảnh báo phải >= 0") }
            return
        }

        val base = localState.value.editingIngredient ?: Ingredient()
        val isNew = base.ingredientId.isBlank()
        val updated = base.copy(
            name = name.trim(),
            unit = unit.trim(),
            stockQuantity = if (isNew) stock else base.stockQuantity,
            minThreshold = threshold
        )
        val actorId = firebaseAuth.currentUser?.uid ?: "local-staff"

        viewModelScope.launch {
            localState.update { it.copy(isSubmitting = true, errorMessage = null) }
            ingredientRepository.saveIngredient(updated, actorId)
                .onSuccess {
                    localState.update {
                        it.copy(
                            isSubmitting = false,
                            showEditDialog = false,
                            editingIngredient = null,
                            successMessage = "Đã lưu nguyên liệu ${updated.name}"
                        )
                    }
                }
                .onFailure { e ->
                    localState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "Lưu nguyên liệu thất bại"
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        localState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
