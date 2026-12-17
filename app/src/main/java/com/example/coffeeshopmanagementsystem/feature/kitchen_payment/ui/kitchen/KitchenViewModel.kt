package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.kitchen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class KitchenTab(val label: String) {
    PENDING("Chờ pha"),
    PREPARING("Đang pha"),
    DONE("Hoàn thành")
}

data class KitchenUiState(
    val isLoading: Boolean = true,
    val selectedTab: KitchenTab = KitchenTab.PENDING,
    val pendingItems: List<OrderItem> = emptyList(),
    val preparingItems: List<OrderItem> = emptyList(),
    val doneItems: List<OrderItem> = emptyList(),
    val updatingItemIds: Set<String> = emptySet(),
    val errorMessage: String? = null,
    val infoMessage: String? = null
) {
    val displayedItems: List<OrderItem>
        get() = when (selectedTab) {
            KitchenTab.PENDING -> pendingItems
            KitchenTab.PREPARING -> preparingItems
            KitchenTab.DONE -> doneItems
        }
}

@HiltViewModel
class KitchenViewModel @Inject constructor(
    private val kitchenRepository: KitchenRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KitchenUiState())
    val uiState: StateFlow<KitchenUiState> = _uiState.asStateFlow()

    init {
        observeKitchenQueue()
    }

    private fun observeKitchenQueue() {
        viewModelScope.launch {
            kitchenRepository.observeKitchenItems()
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage
                                ?: "Không thể tải danh sách pha chế."
                        )
                    }
                }
                .collect { allItems ->
                    val activeItems = allItems.filter { it.prepStatus != KitchenPaymentConstants.PREP_STATUS_SERVED }
                    val pending = activeItems
                        .filter { it.prepStatus == KitchenPaymentConstants.PREP_STATUS_PENDING }
                        .sortedBy { it.createdAt }
                    val preparing = activeItems
                        .filter { it.prepStatus == KitchenPaymentConstants.PREP_STATUS_PREPARING }
                        .sortedBy { it.createdAt }
                    val done = activeItems
                        .filter { it.prepStatus == KitchenPaymentConstants.PREP_STATUS_DONE }
                        .sortedByDescending { it.createdAt }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingItems = pending,
                            preparingItems = preparing,
                            doneItems = done
                        )
                    }
                }
        }
    }

    fun onSelectTab(tab: KitchenTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onStartPreparing(itemId: String) {
        transitionStatus(
            itemId = itemId,
            targetStatus = KitchenPaymentConstants.PREP_STATUS_PREPARING,
            successMessage = "Đã nhận pha chế món."
        )
    }

    fun onMarkDone(itemId: String) {
        transitionStatus(
            itemId = itemId,
            targetStatus = KitchenPaymentConstants.PREP_STATUS_DONE,
            successMessage = "Đã hoàn thành món và báo phục vụ."
        )
    }

    fun onMarkServed(itemId: String) {
        transitionStatus(
            itemId = itemId,
            targetStatus = KitchenPaymentConstants.PREP_STATUS_SERVED,
            successMessage = "Đã phục vụ món cho khách tại bàn!"
        )
    }

    private fun transitionStatus(
        itemId: String,
        targetStatus: String,
        successMessage: String
    ) {
        // Chống nhấn đúp trên cùng 1 món
        if (itemId in _uiState.value.updatingItemIds) return

        _uiState.update {
            it.copy(
                updatingItemIds = it.updatingItemIds + itemId,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = kitchenRepository.updatePrepStatus(
                itemId = itemId,
                targetStatus = targetStatus
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        updatingItemIds = it.updatingItemIds - itemId,
                        infoMessage = successMessage
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        updatingItemIds = it.updatingItemIds - itemId,
                        errorMessage = throwable.localizedMessage
                            ?: "Cập nhật trạng thái món thất bại."
                    )
                }
            }
        }
    }

    fun onDismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onDismissInfo() {
        _uiState.update { it.copy(infoMessage = null) }
    }
}
