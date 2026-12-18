package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.AnalyticsRepository
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.BestSellingProduct
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.DailyRevenuePoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardState())
    val uiState: StateFlow<DashboardState> = _uiState.asStateFlow()

    fun loadAnalytics() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val thirtyDaysAgo = now - 30L * 24 * 60 * 60 * 1000

            val dailyRevenueResult = analyticsRepository.getDailyRevenue(thirtyDaysAgo, now)
            val paymentSummaryResult = analyticsRepository.getCashVsQrSummary(thirtyDaysAgo, now)
            val topProductsResult = analyticsRepository.getTopSellingProducts(
                fromMillis = thirtyDaysAgo,
                toMillis = now,
                limit = 10
            )

            val firstError = dailyRevenueResult.exceptionOrNull()
                ?: paymentSummaryResult.exceptionOrNull()
                ?: topProductsResult.exceptionOrNull()

            val dailyRevenues = dailyRevenueResult.getOrDefault(emptyList())
            val paymentSummary = paymentSummaryResult.getOrNull()
            val topProducts = topProductsResult.getOrDefault(emptyList())

            val totalRevenue = dailyRevenues.sumOf { it.totalRevenue }
            val totalOrders = dailyRevenues.sumOf { it.orderCount }
            val cashTotal = paymentSummary?.cashTotal ?: 0.0
            val qrTotal = paymentSummary?.qrTotal ?: 0.0
            val paymentTotal = cashTotal + qrTotal

            val cashRatio = if (paymentTotal > 0.0) {
                ((cashTotal / paymentTotal) * 100.0).toInt()
            } else {
                0
            }
            val qrRatio = if (paymentTotal > 0.0) {
                100 - cashRatio
            } else {
                0
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    totalRevenue = totalRevenue,
                    totalOrders = totalOrders,
                    dailyRevenues = dailyRevenues,
                    cashTotal = cashTotal,
                    qrTotal = qrTotal,
                    cashRatio = cashRatio,
                    qrRatio = qrRatio,
                    topProducts = topProducts,
                    errorMessage = firstError?.message
                )
            }
        }
    }
}

data class DashboardState(
    val isLoading: Boolean = false,
    val totalRevenue: Double = 0.0,
    val totalOrders: Int = 0,
    val dailyRevenues: List<DailyRevenuePoint> = emptyList(),
    val cashTotal: Double = 0.0,
    val qrTotal: Double = 0.0,
    val cashRatio: Int = 0,
    val qrRatio: Int = 0,
    val topProducts: List<BestSellingProduct> = emptyList(),
    val errorMessage: String? = null
)
