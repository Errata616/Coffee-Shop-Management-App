package com.example.coffeeshopmanagementsystem.core.domain

interface ShiftContract {
    suspend fun getActiveShiftId(staffId: String): String?
    suspend fun recordPaymentToActiveShift(shiftId: String, amount: Double, paymentMethod: String): Result<Unit>
}

class FakeShiftContract : ShiftContract {
    override suspend fun getActiveShiftId(staffId: String): String? {
        return "shift_mock_001"
    }

    override suspend fun recordPaymentToActiveShift(shiftId: String, amount: Double, paymentMethod: String): Result<Unit> {
        return Result.success(Unit)
    }
}
