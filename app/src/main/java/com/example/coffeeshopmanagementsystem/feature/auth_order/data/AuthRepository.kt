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
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val usersCollection = firestore.collection("users")

    val currentUser: com.google.firebase.auth.FirebaseUser?
        get() = auth.currentUser

    suspend fun signIn(email: String, password: String): Result<User> = runCatching {
        require(email.isNotBlank()) { "Email không được để trống" }
        require(password.isNotBlank()) { "Mật khẩu không được để trống" }

        val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val firebaseUser = authResult.user ?: throw Exception("Đăng nhập thất bại")

        val userDoc = usersCollection.document(firebaseUser.uid).get().await()
        val user = (userDoc.toObject(User::class.java) ?: User(
            email = email,
            fullName = firebaseUser.displayName ?: email.substringBefore("@"),
            role = "STAFF",
            isActive = true
        )).copy(uid = firebaseUser.uid)

        require(user.isActive) { "Tài khoản này đã bị khóa hoặc vô hiệu hóa." }
        user
    }

    suspend fun signUp(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: String = "STAFF"
    ): Result<User> = runCatching {
        require(fullName.isNotBlank()) { "Họ tên không được để trống" }
        require(email.isNotBlank()) { "Email không được để trống" }
        require(phone.isNotBlank()) { "Số điện thoại không được để trống" }
        require(password.isNotBlank()) { "Mật khẩu không được để trống" }
        require(password.length >= 6) { "Mật khẩu phải có ít nhất 6 ký tự" }

        val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val firebaseUser = authResult.user ?: throw Exception("Không thể tạo tài khoản")

        val newUser = User(
            uid = firebaseUser.uid,
            fullName = fullName.trim(),
            email = email.trim(),
            phone = phone.trim(),
            role = role.ifBlank { "STAFF" },
            isActive = true,
            createdAt = System.currentTimeMillis()
        )

        usersCollection.document(firebaseUser.uid).set(newUser).await()
        newUser
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        auth.signOut()
    }

    suspend fun getCurrentUserData(): Result<User?> = runCatching {
        val firebaseUser = auth.currentUser ?: return@runCatching null
        val doc = usersCollection.document(firebaseUser.uid).get().await()
        doc.toObject(User::class.java)
    }

    fun observeCurrentUser(): Flow<User?> = callbackFlow {
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }

        val listener = usersCollection.document(firebaseUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(User::class.java)
                trySend(user)
            }
        awaitClose { listener.remove() }
    }
}
