package com.example.coffeeshopmanagementsystem.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.shift_analytics.repository.AnalyticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardState())
    val uiState: StateFlow<DashboardState> = _uiState

    fun loadAnalytics() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val thirtyDaysAgo = now - 30L * 24 * 60 * 60 * 1000

            val revenueByDay = analyticsRepository.getRevenueByDay(thirtyDaysAgo, now)
            val paymentStats = analyticsRepository.getPaymentMethodStats(thirtyDaysAgo, now)
            val topProducts = analyticsRepository.getTopSellingProducts(thirtyDaysAgo, now)

            val totalRevenue = revenueByDay.values.sum()
            val cashRatio = if (totalRevenue > 0) ((paymentStats["CASH"] ?: 0.0) / totalRevenue * 100).toInt() else 0
            val qrRatio = if (totalRevenue > 0) ((paymentStats["VIETQR"] ?: 0.0) / totalRevenue * 100).toInt() else 0

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                totalRevenue = totalRevenue,
                revenueByDay = revenueByDay,
                cashRatio = cashRatio,
                qrRatio = qrRatio,
                topProducts = topProducts.entries.sortedByDescending { it.value }.take(10).associate { it.key to it.value }
            )
        }
    }
}

data class DashboardState(
    val isLoading: Boolean = false,
    val totalRevenue: Double = 0.0,
    val revenueByDay: Map<String, Double> = emptyMap(),
    val cashRatio: Int = 0,
    val qrRatio: Int = 0,
    val topProducts: Map<String, Int> = emptyMap()
)
