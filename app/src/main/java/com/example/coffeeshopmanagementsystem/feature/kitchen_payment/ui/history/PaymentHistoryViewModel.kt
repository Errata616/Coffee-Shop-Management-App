package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.PaymentRepository
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.pdf.InvoicePdfGenerator
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.KitchenPaymentFormatters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class PaymentMethodFilter(val label: String) {
    ALL("Tất cả"),
    CASH("Tiền mặt"),
    VIETQR("VietQR")
}

enum class DateRangeFilter(val label: String) {
    TODAY("Hôm nay"),
    LAST_7_DAYS("7 ngày"),
    ALL("Tất cả")
}

data class PaymentHistoryUiState(
    val isLoading: Boolean = true,
    val allPaidOrders: List<Order> = emptyList(),
    val filteredOrders: List<Order> = emptyList(),
    val searchQuery: String = "",
    val selectedMethodFilter: PaymentMethodFilter = PaymentMethodFilter.ALL,
    val selectedDateFilter: DateRangeFilter = DateRangeFilter.TODAY,
    val selectedOrder: Order? = null,
    val selectedOrderItems: List<OrderItem> = emptyList(),
    val isLoadingOrderItems: Boolean = false,
    val isExportingPdf: Boolean = false,
    val exportedPdfFile: File? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
) {
    val totalRevenue: Double
        get() = filteredOrders.sumOf { it.finalTotal }

    val totalCashRevenue: Double
        get() = filteredOrders
            .filter { it.paymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_CASH }
            .sumOf { it.finalTotal }

    val totalQrRevenue: Double
        get() = filteredOrders
            .filter { it.paymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_VIETQR }
            .sumOf { it.finalTotal }
}

@HiltViewModel
class PaymentHistoryViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val invoicePdfGenerator: InvoicePdfGenerator
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentHistoryUiState())
    val uiState: StateFlow<PaymentHistoryUiState> = _uiState.asStateFlow()

    init {
        observePaidOrders()
    }

    private fun observePaidOrders() {
        viewModelScope.launch {
            paymentRepository.observePaidOrders()
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage
                                ?: "Không thể tải lịch sử thanh toán."
                        )
                    }
                }
                .collect { orders ->
                    _uiState.update { state ->
                        val updated = state.copy(
                            isLoading = false,
                            allPaidOrders = orders
                        )
                        updated.copy(filteredOrders = applyFilters(updated))
                    }
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            val updated = state.copy(searchQuery = query)
            updated.copy(filteredOrders = applyFilters(updated))
        }
    }

    fun onSelectMethodFilter(filter: PaymentMethodFilter) {
        _uiState.update { state ->
            val updated = state.copy(selectedMethodFilter = filter)
            updated.copy(filteredOrders = applyFilters(updated))
        }
    }

    fun onSelectDateFilter(filter: DateRangeFilter) {
        _uiState.update { state ->
            val updated = state.copy(selectedDateFilter = filter)
            updated.copy(filteredOrders = applyFilters(updated))
        }
    }

    fun onSelectOrder(order: Order) {
        _uiState.update {
            it.copy(
                selectedOrder = order,
                selectedOrderItems = emptyList(),
                isLoadingOrderItems = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = paymentRepository.getOrderItemsOnce(order.orderId)
            result.onSuccess { items ->
                val billedItems = items.filter {
                    it.prepStatus != KitchenPaymentConstants.PREP_STATUS_CANCELLED
                }
                _uiState.update {
                    it.copy(
                        selectedOrderItems = billedItems,
                        isLoadingOrderItems = false
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoadingOrderItems = false,
                        errorMessage = throwable.localizedMessage
                            ?: "Không thể tải chi tiết hóa đơn."
                    )
                }
            }
        }
    }

    fun onDismissOrderDetail() {
        _uiState.update {
            it.copy(
                selectedOrder = null,
                selectedOrderItems = emptyList(),
                isLoadingOrderItems = false
            )
        }
    }

    fun onExportSelectedOrderPdf() {
        val state = _uiState.value
        if (state.isExportingPdf) return
        val order = state.selectedOrder ?: return

        _uiState.update { it.copy(isExportingPdf = true, errorMessage = null) }

        viewModelScope.launch {
            val items = state.selectedOrderItems.ifEmpty {
                paymentRepository.getOrderItemsOnce(order.orderId).getOrDefault(emptyList())
            }
            val result = invoicePdfGenerator.generateInvoicePdf(order, items)
            result.onSuccess { file ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        exportedPdfFile = file,
                        infoMessage = "Đã tạo hóa đơn PDF: ${file.name}"
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        errorMessage = throwable.localizedMessage ?: "Không thể xuất hóa đơn PDF."
                    )
                }
            }
        }
    }

    fun onPdfHandled() {
        _uiState.update { it.copy(exportedPdfFile = null) }
    }

    fun onDismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onDismissInfo() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    private fun applyFilters(state: PaymentHistoryUiState): List<Order> {
        val query = state.searchQuery.trim().lowercase()
        val minTime = when (state.selectedDateFilter) {
            DateRangeFilter.TODAY -> KitchenPaymentFormatters.startOfTodayMillis()
            DateRangeFilter.LAST_7_DAYS -> KitchenPaymentFormatters.startOfDaysAgoMillis(6)
            DateRangeFilter.ALL -> 0L
        }

        return state.allPaidOrders.filter { order ->
            val orderTime = order.paidAt ?: order.createdAt
            val matchesDate = orderTime >= minTime

            val matchesMethod = when (state.selectedMethodFilter) {
                PaymentMethodFilter.ALL -> true
                PaymentMethodFilter.CASH ->
                    order.paymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_CASH
                PaymentMethodFilter.VIETQR ->
                    order.paymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_VIETQR
            }

            val matchesQuery = query.isEmpty() ||
                order.orderNumber.lowercase().contains(query) ||
                order.tableName.lowercase().contains(query) ||
                order.staffName.lowercase().contains(query)

            matchesDate && matchesMethod && matchesQuery
        }
    }
}
