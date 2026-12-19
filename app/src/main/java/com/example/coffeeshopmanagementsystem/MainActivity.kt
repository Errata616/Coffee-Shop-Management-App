package com.example.coffeeshopmanagementsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.login.LoginScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.login.LoginViewModel
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.order.CartScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.order.OrderScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.table.TableManagementScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.table.TableMapScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.user.UserManagementScreen
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.history.PaymentHistoryRoute
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.kitchen.KitchenRoute
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.MenuInventoryHomeRoute
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.category.CategoryRoute
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory.IngredientRoute
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory.StockAdjustRoute
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.inventory.StockLogRoute
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.product.ProductEditRoute
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.product.ProductListRoute
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui.DashboardScreen
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui.NotificationScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.CartRepository
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.OrderRepository
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.TableRepository
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data.PaymentRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.CategoryRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.ProductRepository
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui.OpenShiftScreen
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.ui.PromotionScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var tableRepository: TableRepository

    @Inject
    lateinit var categoryRepository: CategoryRepository

    @Inject
    lateinit var productRepository: ProductRepository

    @Inject
    lateinit var cartRepository: CartRepository

    @Inject
    lateinit var orderRepository: OrderRepository

    @Inject
    lateinit var paymentRepository: PaymentRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoffeeShopManagementSystemTheme {
                val loginViewModel: LoginViewModel = hiltViewModel()
                val loginState by loginViewModel.uiState.collectAsState()
                val currentUser = loginState.loggedInUser
                val role = currentUser?.role?.uppercase() ?: "STAFF"
                val isAdmin = role == "ADMIN"
                val isBarista = role == "BARISTA"
                val backStack = remember { mutableStateListOf("login") }
                var selectedTableName by remember { mutableStateOf("Bàn 01") }
                var selectedTableId by remember { mutableStateOf("t1") }
                var selectedProductId by remember { mutableStateOf<String?>(null) }
                var selectedIngredientId by remember { mutableStateOf<String?>(null) }
                val snackbarHostState = remember { SnackbarHostState() }

                val adminOnlyScreens = setOf(
                    "table_management",
                    "menu_inventory",
                    "dashboard",
                    "user_management",
                    "promotions",
                    "categories",
                    "products",
                    "product_edit",
                    "ingredients",
                    "stock_logs",
                    "stock_adjust"
                )
                val requestedScreen = backStack.lastOrNull() ?: "login"
                val currentScreen = when {
                    currentUser == null -> "login"
                    isBarista -> if (requestedScreen == "kitchen" || requestedScreen == "notifications" || requestedScreen == "open_shift") requestedScreen else "kitchen"
                    requestedScreen in adminOnlyScreens && !isAdmin -> "table_map"
                    else -> requestedScreen
                }

                fun navigate(route: String) {
                    backStack.add(route)
                }

                fun navigateAdmin(route: String) {
                    if (isAdmin) navigate(route)
                }

                val onBack: () -> Unit = {
                    if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                }

                BackHandler(enabled = currentUser != null && backStack.size > 1) {
                    onBack()
                }

                LaunchedEffect(loginState.errorMessage, currentUser) {
                    val message = loginState.errorMessage
                    if (currentUser != null && message != null) {
                        snackbarHostState.showSnackbar(message)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        "login" -> LoginScreen(
                            viewModel = loginViewModel,
                            onLoginUserSuccess = {
                                backStack.clear()
                                val r = loginViewModel.uiState.value.loggedInUser?.role?.uppercase() ?: "STAFF"
                                if (r == "BARISTA") {
                                    backStack.add("kitchen")
                                } else {
                                    backStack.add("table_map")
                                }
                            }
                        )

                        "table_map" -> TableMapScreen(
                            tableRepository = tableRepository,
                            userRole = currentUser?.role ?: "STAFF",
                            userFullName = currentUser?.fullName.orEmpty(),
                            onTableClick = { table ->
                                selectedTableName = if (table.areaName.isNotBlank()) "${table.name} - ${table.areaName}" else table.name
                                selectedTableId = table.tableId
                                navigate("order")
                            },
                            onManageTablesClick = { navigateAdmin("table_management") },
                            onMenuInventoryClick = { navigateAdmin("menu_inventory") },
                            onKitchenClick = { navigate("kitchen") },
                            onDashboardClick = { navigateAdmin("dashboard") },
                            onUsersClick = { navigateAdmin("user_management") },
                            onPromotionsClick = { navigateAdmin("promotions") },
                            onNotificationsClick = { navigate("notifications") },
                            onPaymentHistoryClick = { navigate("payment_history") },
                            onShiftClick = { navigate("open_shift") },
                            onBackClick = onBack,
                            onLogoutClick = {
                                loginViewModel.signOut {
                                    backStack.clear()
                                    backStack.add("login")
                                }
                            }
                        )

                        "order" -> OrderScreen(
                            categoryRepository = categoryRepository,
                            productRepository = productRepository,
                            cartRepository = cartRepository,
                            tableName = selectedTableName,
                            onCartClick = { navigate("cart") },
                            onBackClick = onBack
                        )

                        "cart" -> CartScreen(
                            cartRepository = cartRepository,
                            orderRepository = orderRepository,
                            tableId = selectedTableId,
                            tableName = selectedTableName,
                            staffName = currentUser?.fullName ?: "Nhân viên",
                            staffId = currentUser?.uid ?: "staff_001",
                            onCheckoutSuccess = {
                                backStack.clear()
                                backStack.add("table_map")
                            },
                            onBackClick = onBack
                        )

                        "table_management" -> TableManagementScreen(
                            tableRepository = tableRepository,
                            onBackClick = onBack
                        )
                        "user_management" -> UserManagementScreen(onBackClick = onBack)
                        "menu_inventory" -> MenuInventoryHomeRoute(
                            onOpenCategories = { navigateAdmin("categories") },
                            onOpenProducts = { navigateAdmin("products") },
                            onOpenIngredients = { navigateAdmin("ingredients") },
                            onOpenStockLogs = {
                                selectedIngredientId = null
                                navigateAdmin("stock_logs")
                            },
                            onBackClick = onBack
                        )

                        "categories" -> CategoryRoute(onBack = onBack)
                        "products" -> ProductListRoute(
                            onBack = onBack,
                            onNavigateCategories = { navigateAdmin("categories") },
                            onCreateProduct = {
                                selectedProductId = null
                                navigateAdmin("product_edit")
                            },
                            onEditProduct = { productId ->
                                selectedProductId = productId
                                navigateAdmin("product_edit")
                            }
                        )

                        "product_edit" -> ProductEditRoute(
                            onBack = onBack,
                            productId = selectedProductId
                        )
                        "ingredients" -> IngredientRoute(
                            onBack = onBack,
                            onAdjustStock = { ingredientId ->
                                selectedIngredientId = ingredientId
                                navigateAdmin("stock_adjust")
                            },
                            onOpenStockLogs = { ingredientId ->
                                selectedIngredientId = ingredientId
                                navigateAdmin("stock_logs")
                            }
                        )

                        "stock_logs" -> StockLogRoute(
                            onBack = onBack,
                            ingredientId = selectedIngredientId
                        )
                        "stock_adjust" -> StockAdjustRoute(
                            onBack = onBack,
                            ingredientId = selectedIngredientId
                        )
                        "dashboard" -> DashboardScreen(
                            viewModel = hiltViewModel(),
                            onBackClick = onBack
                        )

                        "promotions" -> PromotionScreen(
                            viewModel = hiltViewModel(),
                            onBackClick = onBack
                        )

                        "notifications" -> NotificationScreen(
                            viewModel = hiltViewModel(),
                            role = currentUser?.role ?: "STAFF",
                            onBackClick = onBack
                        )

                        "kitchen" -> KitchenRoute(
                            userRole = currentUser?.role ?: "STAFF",
                            onNavigateBack = onBack,
                            onNotificationsClick = { navigate("notifications") },
                            onLogoutClick = {
                                loginViewModel.signOut {
                                    backStack.clear()
                                    backStack.add("login")
                                }
                            }
                        )
                        "payment_history" -> PaymentHistoryRoute(onNavigateBack = onBack)
                        "open_shift" -> OpenShiftScreen(
                            viewModel = hiltViewModel(),
                            staffId = currentUser?.uid.orEmpty(),
                            staffName = currentUser?.fullName.orEmpty(),
                            onSuccess = onBack,
                            onBackClick = onBack
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
