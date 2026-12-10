package com.example.coffeeshopmanagementsystem.shift_analytics.repository

import com.example.coffeeshopmanagementsystem.shift_analytics.domain.NotificationContract
import com.example.coffeeshopmanagementsystem.shift_analytics.model.Notification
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

    override suspend fun sendNotification(targetRole: String, type: String, title: String, message: String): Result<Unit> {
        return try {
            val docRef = notificationsCollection.document()
            val notification = Notification(
                notificationId = docRef.id,
                targetRole = targetRole,
                type = type,
                title = title,
                message = message,
                createdAt = System.currentTimeMillis()
            )
            docRef.set(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeNotifications(role: String): Flow<List<Notification>> = callbackFlow {
        val listener = notificationsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toObject(Notification::class.java) }
                    // Filter by role manually if not composite indexed, or just return all and filter
                    val filtered = list.filter { it.targetRole == "ALL" || it.targetRole == role }
                        .sortedByDescending { it.createdAt }
                    trySend(filtered)
                }
            }
        awaitClose { listener.remove() }
    }
}
