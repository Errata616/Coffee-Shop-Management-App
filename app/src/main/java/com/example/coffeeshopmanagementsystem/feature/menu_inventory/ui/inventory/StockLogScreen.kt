package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coffeeshopmanagementsystem.core.model.StockLog
import com.example.coffeeshopmanagementsystem.core.model.StockLogType
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.core.theme.ErrorRed
import com.example.coffeeshopmanagementsystem.core.theme.MintAvailable
import com.example.coffeeshopmanagementsystem.core.utils.DateUtils
import com.example.coffeeshopmanagementsystem.core.utils.QuantityFormatter

@Composable
fun StockLogRoute(
    onBack: () -> Unit,
    ingredientId: String? = null,
    viewModel: StockLogViewModel = hiltViewModel()
) {
    LaunchedEffect(ingredientId) {
        viewModel.setIngredientFilter(ingredientId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StockLogScreen(
        uiState = uiState,
        onBack = onBack,
        onSelectTypeFilter = viewModel::onSelectTypeFilter
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockLogScreen(
    uiState: StockLogUiState,
    onBack: () -> Unit,
    onSelectTypeFilter: (String?) -> Unit
) {
    val filters = listOf(
        null to "Tất cả",
        StockLogType.IMPORT to "Nhập kho",
        StockLogType.ORDER_DEDUCT to "Trừ theo đơn",
        StockLogType.MANUAL_ADJUST to "Kiểm kê",
        StockLogType.SPOILAGE to "Hư hỏng"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lịch sử biến động kho") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (typeKey, label) ->
                    FilterChip(
                        selected = uiState.selectedTypeFilter == typeKey,
                        onClick = { onSelectTypeFilter(typeKey) },
                        label = { Text(label) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    uiState.errorMessage != null -> {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    uiState.logs.isEmpty() -> {
                        Text(
                            text = "Chưa có lịch sử biến động kho.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.logs, key = { it.logId }) { log ->
                                StockLogCard(log = log)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockLogCard(log: StockLog) {
    val isIncrease = log.changeAmount >= 0.0
    val deltaColor = if (isIncrease) MintAvailable else ErrorRed
    val sign = if (log.changeAmount > 0.0) "+" else ""
    val typeLabel = when (log.type) {
        StockLogType.IMPORT -> "Nhập kho"
        StockLogType.ORDER_DEDUCT -> "Trừ đơn hàng"
        StockLogType.MANUAL_ADJUST -> "Kiểm kê"
        StockLogType.SPOILAGE -> "Hư hỏng"
        else -> log.type
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${log.ingredientName} • $typeLabel",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (log.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = log.note,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = DateUtils.formatDateTime(log.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "$sign${QuantityFormatter.format(log.changeAmount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = deltaColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StockLogScreenPreview() {
    CoffeeShopManagementSystemTheme {
        StockLogScreen(
            uiState = StockLogUiState(
                isLoading = false,
                logs = listOf(
                    StockLog(
                        logId = "LOG001",
                        ingredientName = "Cà phê hạt",
                        type = StockLogType.IMPORT,
                        changeAmount = 5000.0,
                        note = "Nhập kho đợt 1"
                    )
                )
            ),
            onBack = {},
            onSelectTypeFilter = {}
        )
    }
}
