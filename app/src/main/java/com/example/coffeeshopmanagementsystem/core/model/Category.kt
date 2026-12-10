package com.example.coffeeshopmanagementsystem.core.model

import com.google.firebase.firestore.PropertyName

data class Category(
    val categoryId: String = "",
    val name: String = "",
    val sortOrder: Int = 0,
    
    @get:PropertyName("isActive")
    @set:PropertyName("isActive")
    var isActive: Boolean = true
)
