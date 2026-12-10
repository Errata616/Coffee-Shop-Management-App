package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.StockLog
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.StockLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class StockLogUiState(
    val logs: List<StockLog> = emptyList(),
    val selectedTypeFilter: String? = null,
    val filteredByIngredientId: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class StockLogViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    stockLogRepository: StockLogRepository
) : ViewModel() {

    private val ingredientId: String? = savedStateHandle.get<String>("ingredientId")
        ?.takeIf { it.isNotBlank() }

    private val typeFilter = MutableStateFlow<String?>(null)

    val uiState: StateFlow<StockLogUiState> = combine(
        stockLogRepository.observeStockLogs(ingredientId),
        typeFilter
    ) { logs, selectedType ->
        val filtered = if (selectedType == null) {
            logs
        } else {
            logs.filter { it.type == selectedType }
        }
        StockLogUiState(
            logs = filtered,
            selectedTypeFilter = selectedType,
            filteredByIngredientId = ingredientId,
            isLoading = false
        )
    }.catch { e ->
        emit(
            StockLogUiState(
                filteredByIngredientId = ingredientId,
                isLoading = false,
                errorMessage = e.message ?: "Không thể tải lịch sử kho"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StockLogUiState(filteredByIngredientId = ingredientId)
    )

    fun onSelectTypeFilter(type: String?) {
        typeFilter.update { type }
    }
}
