package com.example.coffeeshopmanagementsystem.shift_analytics.repository

import com.example.coffeeshopmanagementsystem.shift_analytics.domain.ShiftContract
import com.example.coffeeshopmanagementsystem.shift_analytics.model.Shift
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShiftRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : ShiftContract {

    private val shiftsCollection = firestore.collection("shifts")

    override suspend fun getActiveShiftId(staffId: String): String? {
        return try {
            val snapshot = shiftsCollection
                .whereEqualTo("staffId", staffId)
                .whereEqualTo("status", "OPEN")
                .limit(1)
                .get()
                .await()
            if (!snapshot.isEmpty) {
                snapshot.documents.first().id
            } else null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun recordPaymentToActiveShift(shiftId: String, amount: Double, paymentMethod: String): Result<Unit> {
        return try {
            val shiftRef = shiftsCollection.document(shiftId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(shiftRef)
                if (snapshot.exists()) {
                    val shift = snapshot.toObject(Shift::class.java)
                    if (shift != null && shift.status == "OPEN") {
                        if (paymentMethod == "CASH") {
                            val currentTotal = shift.totalCashSales
                            transaction.update(shiftRef, "totalCashSales", currentTotal + amount)
                        } else if (paymentMethod == "VIETQR") {
                            val currentTotal = shift.totalQrSales
                            transaction.update(shiftRef, "totalQrSales", currentTotal + amount)
                        }
                    }
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun openShift(staffId: String, staffName: String, openingCash: Double, note: String): Result<Unit> {
        return try {
            val activeShiftId = getActiveShiftId(staffId)
            if (activeShiftId != null) {
                return Result.failure(Exception("Nhân viên này đã có ca làm việc đang mở."))
            }
            val newShiftRef = shiftsCollection.document()
            val newShift = Shift(
                shiftId = newShiftRef.id,
                staffId = staffId,
                staffName = staffName,
                status = "OPEN",
                openingCash = openingCash,
                expectedClosingCash = openingCash,
                openedAt = System.currentTimeMillis(),
                note = note
            )
            newShiftRef.set(newShift).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getShiftDetails(shiftId: String): Result<Shift> {
        return try {
            val snapshot = shiftsCollection.document(shiftId).get().await()
            val shift = snapshot.toObject(Shift::class.java)
            if (shift != null) Result.success(shift) else Result.failure(Exception("Không tìm thấy ca làm việc"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun closeShift(shiftId: String, actualClosingCash: Double): Result<Unit> {
        return try {
            val shiftRef = shiftsCollection.document(shiftId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(shiftRef)
                if (snapshot.exists()) {
                    val shift = snapshot.toObject(Shift::class.java)
                    if (shift != null && shift.status == "OPEN") {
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
                    } else {
                        throw Exception("Ca làm việc đã đóng hoặc không hợp lệ")
                    }
                } else {
                    throw Exception("Không tìm thấy ca làm việc")
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
