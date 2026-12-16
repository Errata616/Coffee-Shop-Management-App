package com.example.coffeeshopmanagementsystem.core.utils

import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.core.model.Table
import com.example.coffeeshopmanagementsystem.core.model.User

object SeedData {
    val initialUsers = listOf(
        User("admin_001", "Admin Quản Lý", "admin@cafepos.com", "0901234567", "ADMIN", true, System.currentTimeMillis()),
        User("staff_001", "Nguyễn Văn Staff", "staff@cafepos.com", "0902345678", "STAFF", true, System.currentTimeMillis()),
        User("barista_001", "Trần Văn Pha Chế", "barista@cafepos.com", "0903456789", "BARISTA", true, System.currentTimeMillis())
    )

    val initialTables = listOf(
        Table("t1", "Bàn 01", "Tầng 1", 4, "AVAILABLE", null),
        Table("t2", "Bàn 02", "Tầng 1", 2, "AVAILABLE", null),
        Table("t3", "Bàn 03", "Tầng 2", 6, "AVAILABLE", null),
        Table("t4", "Sân 01", "Sân vườn", 4, "AVAILABLE", null)
    )

    val initialCategories = listOf(
        Category("c1", "Cà phê", 1, true),
        Category("c2", "Trà trái cây", 2, true),
        Category("c3", "Bánh ngọt", 3, true)
    )

    val initialProducts = listOf(
        Product(
            productId = "p1",
            name = "Cà phê sữa đá",
            categoryId = "c1",
            basePrice = 25000.0,
            imageUrl = "",
            isAvailable = true
        ),
        Product(
            productId = "p2",
            name = "Trà đào cam sả",
            categoryId = "c2",
            basePrice = 35000.0,
            imageUrl = "",
            isAvailable = true
        )
    )
}
