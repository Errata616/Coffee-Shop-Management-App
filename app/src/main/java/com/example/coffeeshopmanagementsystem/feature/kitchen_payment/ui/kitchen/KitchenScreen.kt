package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.kitchen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.KitchenPaymentConstants
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.KitchenPaymentFormatters

private val PendingColor = Color(0xFFE65100)
private val PreparingColor = Color(0xFF1565C0)
private val DoneColor = Color(0xFF2E7D32)
private val UrgentColor = Color(0xFFC62828)

@Composable
fun KitchenRoute(
    userRole: String = "STAFF",
    onNavigateBack: (() -> Unit)? = null,
    onNotificationsClick: (() -> Unit)? = null,
    onLogoutClick: (() -> Unit)? = null,
    viewModel: KitchenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    KitchenScreen(
        uiState = uiState,
        userRole = userRole,
        onNavigateBack = onNavigateBack,
        onNotificationsClick = onNotificationsClick,
        onLogoutClick = onLogoutClick,
        onSelectTab = viewModel::onSelectTab,
        onStartPreparing = viewModel::onStartPreparing,
        onMarkDone = viewModel::onMarkDone,
        onMarkServed = viewModel::onMarkServed,
        onDismissError = viewModel::onDismissError,
        onDismissInfo = viewModel::onDismissInfo
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenScreen(
    uiState: KitchenUiState,
    userRole: String = "STAFF",
    onNavigateBack: (() -> Unit)? = null,
    onNotificationsClick: (() -> Unit)? = null,
    onLogoutClick: (() -> Unit)? = null,
    onSelectTab: (KitchenTab) -> Unit,
    onStartPreparing: (String) -> Unit,
    onMarkDone: (String) -> Unit,
    onMarkServed: (String) -> Unit,
    onDismissError: () -> Unit,
    onDismissInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var menuExpanded by remember { mutableStateOf(false) }

    val isStaff = userRole.uppercase() == "STAFF"

    LaunchedEffect(isStaff) {
        if (isStaff && uiState.selectedTab != KitchenTab.DONE) {
            onSelectTab(KitchenTab.DONE)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onDismissError()
    }

    LaunchedEffect(uiState.infoMessage) {
        val message = uiState.infoMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onDismissInfo()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isStaff) "Màn hình Phục vụ (Serving)" else "Màn hình pha chế (KDS)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isStaff) "Danh sách món sẵn sàng phục vụ khách" else "${uiState.pendingItems.size} chờ pha • ${uiState.preparingItems.size} đang pha",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại"
                            )
                        }
                    }
                },
                actions = {
                    if (onNotificationsClick != null || onLogoutClick != null) {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            if (onNotificationsClick != null) {
                                DropdownMenuItem(
                                    text = { Text("Thông báo nội bộ") },
                                    onClick = { menuExpanded = false; onNotificationsClick() },
                                    leadingIcon = { Icon(Icons.Default.Notifications, contentDescription = null) }
                                )
                            }
                            if (onLogoutClick != null) {
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Đăng xuất", color = MaterialTheme.colorScheme.error) },
                                    onClick = { menuExpanded = false; onLogoutClick() },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                                )
                            }
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isStaff) {
                KitchenStatusTabs(
                    selectedTab = uiState.selectedTab,
                    pendingCount = uiState.pendingItems.size,
                    preparingCount = uiState.preparingItems.size,
                    doneCount = uiState.doneItems.size,
                    onSelectTab = onSelectTab
                )
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Danh sách món đã xong (Sẵn sàng phục vụ khách)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.displayedItems.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = emptyMessageForTab(uiState.selectedTab),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.displayedItems,
                            key = { it.itemId }
                        ) { item ->
                            KitchenTicketCard(
                                item = item,
                                isUpdating = item.itemId in uiState.updatingItemIds,
                                canMarkServed = !userRole.equals("BARISTA", ignoreCase = true),
                                onStartPreparing = { onStartPreparing(item.itemId) },
                                onMarkDone = { onMarkDone(item.itemId) },
                                onMarkServed = { onMarkServed(item.itemId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KitchenStatusTabs(
    selectedTab: KitchenTab,
    pendingCount: Int,
    preparingCount: Int,
    doneCount: Int,
    onSelectTab: (KitchenTab) -> Unit
) {
    val tabs = KitchenTab.entries
    TabRow(selectedTabIndex = tabs.indexOf(selectedTab)) {
        tabs.forEach { tab ->
            val count = when (tab) {
                KitchenTab.PENDING -> pendingCount
                KitchenTab.PREPARING -> preparingCount
                KitchenTab.DONE -> doneCount
            }
            Tab(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                text = {
                    Text(
                        text = "${tab.label} ($count)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }
    }
}

@Composable
private fun KitchenTicketCard(
    item: OrderItem,
    isUpdating: Boolean,
    canMarkServed: Boolean = true,
    onStartPreparing: () -> Unit,
    onMarkDone: () -> Unit,
    onMarkServed: () -> Unit
) {
    val elapsedMinutes = KitchenPaymentFormatters.elapsedMinutes(item.createdAt)
    val isUrgent = item.prepStatus != KitchenPaymentConstants.PREP_STATUS_DONE && elapsedMinutes >= 10L

    val accentColor = when {
        isUrgent -> UrgentColor
        item.prepStatus == KitchenPaymentConstants.PREP_STATUS_PENDING -> PendingColor
        item.prepStatus == KitchenPaymentConstants.PREP_STATUS_PREPARING -> PreparingColor
        else -> DoneColor
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isUrgent) 1.5.dp else 1.dp, accentColor.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Hàng tiêu đề: Tên bàn + trạng thái + thời gian chờ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = item.tableName.ifBlank { "Mang đi" },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    if (isUrgent) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Chờ lâu",
                            tint = UrgentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = KitchenPaymentFormatters.formatTime(item.createdAt),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = KitchenPaymentFormatters.formatElapsedMinutes(item.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUrgent) UrgentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            // Tên món & số lượng
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.productName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (item.sizeName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Size: ${item.sizeName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "x${item.quantity}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (item.toppings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Topping: ${item.toppings.joinToString(", ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (item.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = PendingColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ghi chú: ${item.note}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = PendingColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nút hành động theo trạng thái hiện tại
            when (item.prepStatus) {
                KitchenPaymentConstants.PREP_STATUS_PENDING -> {
                    Button(
                        onClick = onStartPreparing,
                        enabled = !isUpdating,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PreparingColor)
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Đang cập nhật...")
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bắt đầu pha chế")
                        }
                    }
                }

                KitchenPaymentConstants.PREP_STATUS_PREPARING -> {
                    Button(
                        onClick = onMarkDone,
                        enabled = !isUpdating,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = DoneColor)
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Đang hoàn tất...")
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hoàn thành & Báo phục vụ")
                        }
                    }
                }

                KitchenPaymentConstants.PREP_STATUS_DONE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = DoneColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Đã pha xong, sẵn sàng phục vụ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = DoneColor
                            )
                        }

                        if (canMarkServed) {
                            Button(
                                onClick = onMarkServed,
                                enabled = !isUpdating,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                if (isUpdating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Đang cập nhật...")
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Đã phục vụ bàn")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun emptyMessageForTab(tab: KitchenTab): String = when (tab) {
    KitchenTab.PENDING -> "Không có món nào đang chờ pha"
    KitchenTab.PREPARING -> "Chưa có món nào đang pha chế"
    KitchenTab.DONE -> "Chưa có món nào hoàn thành"
}

@Preview(showBackground = true)
@Composable
fun KitchenScreenPreview() {
    CoffeeShopManagementSystemTheme {
        KitchenScreen(
            uiState = KitchenUiState(
                isLoading = false,
                pendingItems = listOf(
                    OrderItem(
                        itemId = "ITEM001",
                        orderId = "ORD001",
                        productName = "Cà phê sữa đá",
                        quantity = 2,
                        sizeName = "M",
                        tableName = "Bàn 01",
                        prepStatus = KitchenPaymentConstants.PREP_STATUS_PENDING
                    )
                )
            ),
            onSelectTab = {},
            onStartPreparing = {},
            onMarkDone = {},
            onMarkServed = {},
            onDismissError = {},
            onDismissInfo = {}
        )
    }
}
