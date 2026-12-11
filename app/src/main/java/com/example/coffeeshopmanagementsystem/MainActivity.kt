package com.example.coffeeshopmanagementsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.login.LoginScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.table.TableMapScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.order.OrderScreen
import com.example.coffeeshopmanagementsystem.feature.auth_order.ui.order.CartScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoffeeShopManagementSystemTheme {
                var currentScreen by remember { mutableStateOf("login") }
                var selectedTableName by remember { mutableStateOf("Bàn 01") }

                when (currentScreen) {
                    "login" -> LoginScreen(
                        onLoginSuccess = { currentScreen = "table_map" }
                    )
                    "table_map" -> TableMapScreen(
                        onTableClick = { table ->
                            selectedTableName = table.name
                            currentScreen = "order"
                        },
                        onManageTablesClick = {
                            // Can navigate to table management if needed
                        }
                    )
                    "order" -> OrderScreen(
                        tableName = selectedTableName,
                        onCartClick = { currentScreen = "cart" }
                    )
                    "cart" -> CartScreen(
                        tableName = selectedTableName,
                        onCheckoutSuccess = { currentScreen = "table_map" }
                    )
                }
            }
        }
    }
}
