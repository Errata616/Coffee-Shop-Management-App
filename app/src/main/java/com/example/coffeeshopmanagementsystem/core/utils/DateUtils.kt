package com.example.coffeeshopmanagementsystem.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi", "VN"))

    fun formatTimestamp(timestamp: Long): String {
        if (timestamp <= 0L) return ""
        return dateFormat.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        return formatTimestamp(timestamp)
    }
}
