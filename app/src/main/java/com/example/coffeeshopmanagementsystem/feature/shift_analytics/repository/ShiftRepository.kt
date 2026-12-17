package com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository

import com.example.coffeeshopmanagementsystem.core.domain.ShiftContract
import com.example.coffeeshopmanagementsystem.core.model.Shift
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShiftRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : ShiftContract {

    private val shiftsCollection = firestore.collection("shifts")

    private suspend fun findActiveShiftIdOrThrow(staffId: String): String? {
        val snapshot = shiftsCollection
            .whereEqualTo("staffId", staffId)
            .whereEqualTo("status", "OPEN")
            .limit(1)
            .get()
            .await()
        return snapshot.documents.firstOrNull()?.id
    }

    override suspend fun getActiveShiftId(staffId: String): String? {
        if (staffId.isBlank()) return null
        return try {
            findActiveShiftIdOrThrow(staffId)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun recordPaymentToActiveShift(
        shiftId: String,
        amount: Double,
        paymentMethod: String
    ): Result<Unit> {
        if (shiftId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã ca làm việc không hợp lệ"))
        }
        if (amount < 0.0) {
            return Result.failure(IllegalArgumentException("Số tiền thanh toán không được âm"))
        }
        val normalizedMethod = paymentMethod.trim().uppercase()
        if (normalizedMethod != "CASH" && normalizedMethod != "VIETQR") {
            return Result.failure(IllegalArgumentException("Phương thức thanh toán không hợp lệ: $paymentMethod"))
        }

        return try {
            val shiftRef = shiftsCollection.document(shiftId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(shiftRef)
                if (!snapshot.exists()) {
                    throw IllegalStateException("Không tìm thấy ca làm việc")
                }
                val shift = snapshot.toObject(Shift::class.java)
                    ?: throw IllegalStateException("Dữ liệu ca làm việc không hợp lệ")
                if (shift.status != "OPEN") {
                    throw IllegalStateException("Ca làm việc đã đóng hoặc không hợp lệ")
                }

                if (normalizedMethod == "CASH") {
                    val newCashSales = shift.totalCashSales + amount
                    val newExpectedClosingCash = shift.openingCash + newCashSales
                    transaction.update(
                        shiftRef,
                        "totalCashSales", newCashSales,
                        "expectedClosingCash", newExpectedClosingCash
                    )
                } else {
                    val newQrSales = shift.totalQrSales + amount
                    transaction.update(shiftRef, "totalQrSales", newQrSales)
                }
                Unit
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun openShift(
        staffId: String,
        staffName: String,
        openingCash: Double,
        note: String
    ): Result<Unit> {
        if (staffId.isBlank()) {
            return Result.failure(IllegalArgumentException("Không xác định được nhân viên mở ca"))
        }
        if (openingCash < 0.0) {
            return Result.failure(IllegalArgumentException("Tiền đầu ca không được âm"))
        }

        return try {
            val activeShiftId = findActiveShiftIdOrThrow(staffId)
            if (activeShiftId != null) {
                return Result.failure(IllegalStateException("Nhân viên này đã có ca làm việc đang mở."))
            }
            val newShiftRef = shiftsCollection.document()
            val newShift = Shift(
                shiftId = newShiftRef.id,
                staffId = staffId,
                staffName = staffName.trim(),
                status = "OPEN",
                openingCash = openingCash,
                totalCashSales = 0.0,
                totalQrSales = 0.0,
                expectedClosingCash = openingCash,
                openedAt = System.currentTimeMillis(),
                note = note.trim()
            )
            newShiftRef.set(newShift).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getShiftDetails(shiftId: String): Result<Shift> {
        if (shiftId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã ca làm việc không hợp lệ"))
        }
        return try {
            val snapshot = shiftsCollection.document(shiftId).get().await()
            val shift = snapshot.toObject(Shift::class.java)
            if (shift != null) {
                Result.success(shift)
            } else {
                Result.failure(IllegalStateException("Không tìm thấy ca làm việc"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun closeShift(shiftId: String, actualClosingCash: Double): Result<Unit> {
        if (shiftId.isBlank()) {
            return Result.failure(IllegalArgumentException("Mã ca làm việc không hợp lệ"))
        }
        if (actualClosingCash < 0.0) {
            return Result.failure(IllegalArgumentException("Tiền thực tế trong két không được âm"))
        }

        return try {
            val shiftRef = shiftsCollection.document(shiftId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(shiftRef)
                if (!snapshot.exists()) {
                    throw IllegalStateException("Không tìm thấy ca làm việc")
                }
                val shift = snapshot.toObject(Shift::class.java)
                if (shift == null || shift.status != "OPEN") {
                    throw IllegalStateException("Ca làm việc đã đóng hoặc không hợp lệ")
                }

                val expectedCash = shift.openingCash + shift.totalCashSales
                val discrepancy = actualClosingCash - expectedCash
                transaction.update(
                    shiftRef,
                    "status", "CLOSED",
                    "expectedClosingCash", expectedCash,
                    "actualClosingCash", actualClosingCash,
                    "discrepancy", discrepancy,
                    "closedAt", System.currentTimeMillis()
                )
                Unit
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
