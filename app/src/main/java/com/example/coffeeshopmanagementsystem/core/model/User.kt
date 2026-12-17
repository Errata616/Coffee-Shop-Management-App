package com.example.coffeeshopmanagementsystem.core.model

import com.google.firebase.firestore.PropertyName

data class User(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "STAFF", // "ADMIN" | "STAFF" | "BARISTA"

    @get:PropertyName("isActive")
    @set:PropertyName("isActive")
    var isActive: Boolean = true,

    val createdAt: Long = 0L
)
