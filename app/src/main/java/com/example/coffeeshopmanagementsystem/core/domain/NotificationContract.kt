package com.example.coffeeshopmanagementsystem.core.domain

interface NotificationContract {
    suspend fun sendNotification(targetRole: String, type: String, title: String, message: String): Result<Unit>
}

class FakeNotificationContract : NotificationContract {
    override suspend fun sendNotification(targetRole: String, type: String, title: String, message: String): Result<Unit> {
        return Result.success(Unit)
    }
}
