package com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository

import com.example.coffeeshopmanagementsystem.core.domain.NotificationContract
import com.example.coffeeshopmanagementsystem.core.model.Notification
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : NotificationContract {

    private val notificationsCollection = firestore.collection("notifications")

    override suspend fun sendNotification(
        targetRole: String,
        type: String,
        title: String,
        message: String
    ): Result<Unit> {
        val trimmedTitle = title.trim()
        val trimmedMessage = message.trim()
        if (trimmedTitle.isEmpty() || trimmedMessage.isEmpty()) {
            return Result.failure(IllegalArgumentException("Tiêu đề và nội dung thông báo không được để trống"))
        }

        val normalizedRole = targetRole.trim().uppercase().ifEmpty { "ALL" }
        val normalizedType = type.trim().uppercase().ifEmpty { "ADMIN_NOTICE" }

        return try {
            val docRef = notificationsCollection.document()
            val notification = Notification(
                notificationId = docRef.id,
                targetRole = normalizedRole,
                type = normalizedType,
                title = trimmedTitle,
                message = trimmedMessage,
                createdAt = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeNotifications(role: String): Flow<List<Notification>> = callbackFlow {
        val normalizedRole = role.trim().uppercase().ifEmpty { "STAFF" }
        val targetRoles = listOf("ALL", normalizedRole).distinct()

        val listener = notificationsCollection
            .whereIn("targetRole", targetRoles)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents
                        .mapNotNull { it.toObject(Notification::class.java) }
                        .sortedByDescending { it.createdAt }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }
}
