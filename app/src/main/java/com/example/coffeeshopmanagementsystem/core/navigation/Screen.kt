package com.example.coffeeshopmanagementsystem.core.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object TableMap : Screen("table_map")
    object TableManagement : Screen("table_management")
    object UserManagement : Screen("user_management")
    object Order : Screen("order/{tableId}") {
        fun createRoute(tableId: String) = "order/$tableId"
    }
    object Cart : Screen("cart/{orderId}") {
        fun createRoute(orderId: String) = "cart/$orderId"
    }
    object OrderDetail : Screen("order_detail/{orderId}") {
        fun createRoute(orderId: String) = "order_detail/$orderId"
    }
}
