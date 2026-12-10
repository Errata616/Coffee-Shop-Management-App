package com.example.coffeeshopmanagementsystem.core.model

data class Notification(
    val notificationId: String = "",
    val targetRole: String = "ALL", // "ALL" | "ADMIN" | "STAFF" | "BARISTA"
    val type: String = "ADMIN_NOTICE", // "ORDER_READY" | "LOW_STOCK" | "ADMIN_NOTICE"
    val title: String = "",
    val message: String = "",
    val createdAt: Long = 0L
)
