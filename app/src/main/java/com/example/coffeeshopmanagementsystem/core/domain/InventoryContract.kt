package com.example.coffeeshopmanagementsystem.core.domain

import com.example.coffeeshopmanagementsystem.core.model.OrderItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface InventoryContract {
    suspend fun deductStockForOrder(items: List<OrderItem>, actorId: String): Result<Unit>
    suspend fun syncProductAvailability(): Result<Unit>
}

class FakeInventoryContract : InventoryContract {
    override suspend fun deductStockForOrder(items: List<OrderItem>, actorId: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun syncProductAvailability(): Result<Unit> {
        return Result.success(Unit)
    }
}
