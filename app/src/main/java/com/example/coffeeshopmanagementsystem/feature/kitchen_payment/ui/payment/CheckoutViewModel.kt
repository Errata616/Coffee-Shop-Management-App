package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.domain.PromotionDiscountResult
import com.example.coffeeshopmanagementsystem.core.model.Order
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.core.model.Promotion
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.PaymentRepository
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.PaymentRequest
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.pdf.InvoicePdfGenerator
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.VietQrAccountConfig
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.VietQrUrlBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import kotlin.math.max

data class CheckoutUiState(
    val isLoading: Boolean = true,
    val order: Order? = null,
    val billedItems: List<OrderItem> = emptyList(),
    val subTotal: Double = 0.0,
    val activePromotions: List<Promotion> = emptyList(),
    val promotionCodeInput: String = "",
    val appliedPromotion: PromotionDiscountResult? = null,
    val isApplyingPromotion: Boolean = false,
    val selectedPaymentMethod: String = KitchenPaymentConstants.PAYMENT_METHOD_CASH,
    val cashReceivedInput: String = "",
    val vietQrConfig: VietQrAccountConfig = VietQrAccountConfig(),
    val isSubmitting: Boolean = false,
    val paidOrderResult: Order? = null,
    val paidItemsSnapshot: List<OrderItem> = emptyList(),
    val postPaymentWarnings: List<String> = emptyList(),
    val isExportingPdf: Boolean = false,
    val exportedPdfFile: File? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
) {
    val discountAmount: Double
        get() = (appliedPromotion?.discountAmount ?: 0.0).coerceIn(0.0, subTotal)

    val finalTotal: Double
        get() = max(0.0, subTotal - discountAmount)

    val cashReceivedValue: Double?
        get() = cashReceivedInput.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()

    val changeAmount: Double?
        get() = cashReceivedValue?.let { received -> received - finalTotal }

    val vietQrImageUrl: String
        get() {
            val code = order?.orderNumber?.takeIf { it.isNotBlank() }
                ?: order?.orderId
                ?: "CAFEPOS"
            return VietQrUrlBuilder.build(
                amount = finalTotal,
                orderCode = code,
                config = vietQrConfig
            )
        }

    val canSubmitPayment: Boolean
        get() = !isLoading &&
            !isSubmitting &&
            order != null &&
            order.status == KitchenPaymentConstants.ORDER_STATUS_OPEN &&
            billedItems.isNotEmpty() &&
            paidOrderResult == null
}

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val invoicePdfGenerator: InvoicePdfGenerator
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private var loadedOrderId: String? = null
    private var currentActorId: String = ""
    private var orderJob: Job? = null
    private var itemsJob: Job? = null
    private var promoJob: Job? = null

    fun initialize(orderId: String, currentStaffId: String) {
        currentActorId = currentStaffId
        if (loadedOrderId == orderId && orderJob?.isActive == true) return
        loadedOrderId = orderId

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        // Đánh dấu bàn chuyển sang PAYMENT_PENDING khi bắt đầu thanh toán
        viewModelScope.launch {
            paymentRepository.markTablePaymentPending(orderId)
        }

        orderJob?.cancel()
        orderJob = viewModelScope.launch {
            paymentRepository.observeOrder(orderId)
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: "Không thể tải thông tin đơn hàng."
                        )
                    }
                }
                .collect { order ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            order = order,
                            errorMessage = if (order == null) "Không tìm thấy đơn hàng." else state.errorMessage
                        )
                    }
                }
        }

        itemsJob?.cancel()
        itemsJob = viewModelScope.launch {
            paymentRepository.observeOrderItems(orderId)
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: "Không thể tải danh sách món."
                        )
                    }
                }
                .collect { allItems ->
                    val activeItems = allItems.filter {
                        it.prepStatus != KitchenPaymentConstants.PREP_STATUS_CANCELLED &&
                            it.quantity > 0 &&
                            it.unitPrice >= 0.0
                    }
                    val newSubTotal = activeItems.sumOf { it.unitPrice * it.quantity }
                    _uiState.update { state ->
                        val previousApplied = state.appliedPromotion
                        val adjustedApplied = if (previousApplied != null && newSubTotal < previousApplied.discountAmount) {
                            previousApplied.copy(discountAmount = newSubTotal)
                        } else {
                            previousApplied
                        }
                        state.copy(
                            isLoading = false,
                            billedItems = activeItems,
                            subTotal = newSubTotal,
                            appliedPromotion = adjustedApplied
                        )
                    }
                }
        }

        promoJob?.cancel()
        promoJob = viewModelScope.launch {
            paymentRepository.observeActivePromotions()
                .catch { /* Không làm gián đoạn thanh toán nếu danh sách gợi ý khuyến mãi lỗi */ }
                .collect { promotions ->
                    _uiState.update { it.copy(activePromotions = promotions) }
                }
        }
    }

    fun onPromotionCodeChanged(code: String) {
        _uiState.update { it.copy(promotionCodeInput = code.uppercase()) }
    }

    fun onSelectPromotionSuggestion(promotion: Promotion) {
        _uiState.update { it.copy(promotionCodeInput = promotion.code.uppercase()) }
        onApplyPromotion()
    }

    fun onApplyPromotion() {
        val currentState = _uiState.value
        if (currentState.isApplyingPromotion) return
        val code = currentState.promotionCodeInput.trim()
        if (code.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập mã giảm giá.") }
            return
        }

        _uiState.update { it.copy(isApplyingPromotion = true, errorMessage = null) }

        viewModelScope.launch {
            val result = paymentRepository.validateAndCalculateDiscount(
                code = code,
                subTotal = currentState.subTotal
            )
            result.onSuccess { discountResult ->
                val validDiscount = discountResult.discountAmount.coerceAtLeast(0.0)
                _uiState.update {
                    it.copy(
                        isApplyingPromotion = false,
                        appliedPromotion = discountResult.copy(discountAmount = validDiscount),
                        infoMessage = "Đã áp dụng mã ${discountResult.promotionCode}."
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isApplyingPromotion = false,
                        appliedPromotion = null,
                        errorMessage = throwable.localizedMessage ?: "Mã giảm giá không hợp lệ."
                    )
                }
            }
        }
    }

    fun onClearPromotion() {
        _uiState.update {
            it.copy(
                promotionCodeInput = "",
                appliedPromotion = null,
                infoMessage = "Đã gỡ mã giảm giá."
            )
        }
    }

    fun onSelectPaymentMethod(method: String) {
        if (method != KitchenPaymentConstants.PAYMENT_METHOD_CASH &&
            method != KitchenPaymentConstants.PAYMENT_METHOD_VIETQR
        ) return
        _uiState.update { it.copy(selectedPaymentMethod = method, errorMessage = null) }
    }

    fun onCashReceivedChanged(rawInput: String) {
        val digitsOnly = rawInput.filter { it.isDigit() }
        _uiState.update { it.copy(cashReceivedInput = digitsOnly) }
    }

    fun onQuickCashSelected(amount: Long) {
        if (amount < 0L) return
        _uiState.update { it.copy(cashReceivedInput = amount.toString()) }
    }

    fun onConfirmPayment() {
        val state = _uiState.value
        // Chống nhấn đúp gây trùng giao dịch
        if (!state.canSubmitPayment) return
        val order = state.order ?: return

        if (state.selectedPaymentMethod == KitchenPaymentConstants.PAYMENT_METHOD_CASH) {
            val received = state.cashReceivedValue
            if (received != null && received < 0.0) {
                _uiState.update { it.copy(errorMessage = "Số tiền khách đưa không được âm.") }
                return
            }
            if (received != null && received < state.finalTotal) {
                _uiState.update { it.copy(errorMessage = "Số tiền khách đưa nhỏ hơn tổng thanh toán.") }
                return
            }
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            val actorId = currentActorId.ifBlank { order.staffId }
            val result = paymentRepository.processPayment(
                PaymentRequest(
                    orderId = order.orderId,
                    actorId = actorId,
                    paymentMethod = state.selectedPaymentMethod,
                    promotionCode = state.appliedPromotion?.promotionCode,
                    discountAmount = state.discountAmount
                )
            )

            result.onSuccess { completion ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        order = completion.paidOrder,
                        paidOrderResult = completion.paidOrder,
                        paidItemsSnapshot = completion.billedItems,
                        postPaymentWarnings = completion.postPaymentWarnings,
                        infoMessage = "Thanh toán đơn ${completion.paidOrder.orderNumber} thành công!"
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = throwable.localizedMessage
                            ?: "Thanh toán thất bại, vui lòng thử lại."
                    )
                }
            }
        }
    }

    fun onExportPaidInvoicePdf() {
        val state = _uiState.value
        if (state.isExportingPdf) return
        val paidOrder = state.paidOrderResult ?: state.order ?: return
        val items = state.paidItemsSnapshot.ifEmpty { state.billedItems }

        _uiState.update { it.copy(isExportingPdf = true, errorMessage = null) }

        viewModelScope.launch {
            val result = invoicePdfGenerator.generateInvoicePdf(paidOrder, items)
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

    fun onCancelAndExit(onExited: () -> Unit) {
        val orderId = loadedOrderId
        val isStillOpen = _uiState.value.order?.status == KitchenPaymentConstants.ORDER_STATUS_OPEN &&
            _uiState.value.paidOrderResult == null

        if (orderId != null && isStillOpen) {
            viewModelScope.launch {
                paymentRepository.revertTableToOccupiedIfPending(orderId)
                onExited()
            }
        } else {
            onExited()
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
}
