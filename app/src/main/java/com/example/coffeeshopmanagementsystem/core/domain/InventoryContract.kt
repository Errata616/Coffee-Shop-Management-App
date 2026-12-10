package com.example.coffeeshopmanagementsystem.core.domain

import com.example.coffeeshopmanagementsystem.core.model.OrderItem

interface InventoryContract {
    suspend fun deductStockForOrder(
        items: List<OrderItem>,
        actorId: String
    ): Result<Unit>

    suspend fun syncProductAvailability(): Result<Unit>
}
