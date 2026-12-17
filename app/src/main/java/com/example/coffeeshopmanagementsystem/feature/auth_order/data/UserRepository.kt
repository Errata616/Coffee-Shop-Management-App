package com.example.coffeeshopmanagementsystem.feature.auth_order.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val usersCollection = firestore.collection("users")

    fun observeUsers(): Flow<List<User>> = callbackFlow {
        val listener = usersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val users = snapshot?.documents
                ?.mapNotNull { it.toObject(User::class.java) }
                ?.sortedBy { it.fullName }
                ?: emptyList()
            trySend(users)
        }
        awaitClose { listener.remove() }
    }

    suspend fun saveUser(user: User, password: String?): Result<Unit> = runCatching {
        require(user.email.isNotBlank()) { "Email không được để trống" }
        require(user.fullName.isNotBlank()) { "Họ tên không được để trống" }

        val uid = if (user.uid.isBlank()) {
            require(!password.isNullOrBlank()) { "Mật khẩu là bắt buộc khi tạo tài khoản mới" }
            val authResult = auth.createUserWithEmailAndPassword(user.email.trim(), password).await()
            val newUid = authResult.user?.uid ?: throw Exception("Không thể tạo tài khoản Auth")
            newUid
        } else {
            user.uid
        }

        val userToSave = user.copy(
            uid = uid,
            createdAt = if (user.createdAt == 0L) System.currentTimeMillis() else user.createdAt
        )

        usersCollection.document(uid).set(userToSave).await()
    }

    suspend fun setUserActive(uid: String, isActive: Boolean): Result<Unit> = runCatching {
        require(uid.isNotBlank()) { "Thiếu mã người dùng" }
        usersCollection.document(uid).update("isActive", isActive).await()
    }

    suspend fun getUser(uid: String): Result<User?> = runCatching {
        val doc = usersCollection.document(uid).get().await()
        doc.toObject(User::class.java)
    }
}
