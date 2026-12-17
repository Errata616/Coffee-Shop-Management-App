package com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.AnalyticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

            val dailyRevResult = analyticsRepository.getDailyRevenue(thirtyDaysAgo, now)
            val summaryResult = analyticsRepository.getCashVsQrSummary(thirtyDaysAgo, now)
            val topProductsResult = analyticsRepository.getTopSellingProducts(10)

            val revenueByDay = mutableMapOf<String, Double>()
            val dateFormat = SimpleDateFormat("dd/MM", Locale("vi", "VN"))
            dailyRevResult.getOrNull()?.forEach { point ->
                val dateStr = dateFormat.format(Date(point.dayEpochMillis))
                revenueByDay[dateStr] = point.totalRevenue
            }

            val summary = summaryResult.getOrNull()
            val cashTotal = summary?.cashTotal ?: 0.0
            val qrTotal = summary?.qrTotal ?: 0.0
            val totalRevenue = cashTotal + qrTotal

            val cashRatio = if (totalRevenue > 0) ((cashTotal / totalRevenue) * 100).toInt() else 0
            val qrRatio = if (totalRevenue > 0) ((qrTotal / totalRevenue) * 100).toInt() else 0

            val topProductsMap = mutableMapOf<String, Int>()
            topProductsResult.getOrNull()?.forEach { product ->
                topProductsMap[product.productName] = product.totalQuantity
            }

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                totalRevenue = totalRevenue,
                revenueByDay = revenueByDay,
                cashRatio = cashRatio,
                qrRatio = qrRatio,
                topProducts = topProductsMap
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
