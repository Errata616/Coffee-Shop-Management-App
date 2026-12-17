package com.example.coffeeshopmanagementsystem.core.utils

import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.core.model.ProductOption
import com.example.coffeeshopmanagementsystem.core.model.RecipeItem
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
        Category("c3", "Bánh ngọt", 3, true),
        Category("c4", "Đá xay & Matcha", 4, true)
    )

    val initialIngredients = listOf(
        // Tồn kho bình thường
        Ingredient("ing_coffee", "Cà phê hạt Arabica", "g", 2500.0, 500.0, System.currentTimeMillis()),
        Ingredient("ing_condensed_milk", "Sữa đặc", "ml", 1200.0, 300.0, System.currentTimeMillis()),
        Ingredient("ing_oolong_tea", "Trà ô long", "g", 1000.0, 200.0, System.currentTimeMillis()),
        Ingredient("ing_sugar_syrup", "Đường nước", "ml", 2000.0, 400.0, System.currentTimeMillis()),
        Ingredient("ing_matcha", "Bột Matcha Nhật", "g", 600.0, 150.0, System.currentTimeMillis()),
        // Sắp hết hàng (<= minThreshold) để test cảnh báo LOW_STOCK
        Ingredient("ing_fresh_milk", "Sữa tươi thanh trùng", "ml", 250.0, 300.0, System.currentTimeMillis()),
        Ingredient("ing_peach", "Đào ngâm", "hộp", 2.0, 2.0, System.currentTimeMillis()),
        // Hết hàng (= 0) để test tự động tắt món (isAvailable = false)
        Ingredient("ing_vanilla_syrup", "Siro Vani", "ml", 0.0, 100.0, System.currentTimeMillis())
    )

    private val defaultSizes = listOf(
        ProductOption("s_s", "S", 0.0),
        ProductOption("s_m", "M", 5000.0),
        ProductOption("s_l", "L", 10000.0)
    )

    private val defaultToppings = listOf(
        ProductOption("t_pearl", "Trân châu trắng", 7000.0),
        ProductOption("t_cheese", "Kem cheese", 10000.0)
    )

    val initialProducts = listOf(
        Product(
            productId = "p1",
            name = "Cà phê sữa đá",
            categoryId = "c1",
            basePrice = 25000.0,
            imageUrl = "",
            sizes = defaultSizes,
            toppings = listOf(ProductOption("t_cheese", "Kem cheese", 10000.0)),
            recipe = listOf(
                RecipeItem("ing_coffee", "Cà phê hạt Arabica", 20.0),
                RecipeItem("ing_condensed_milk", "Sữa đặc", 30.0)
            ),
            isAvailable = true
        ),
        Product(
            productId = "p2",
            name = "Trà đào cam sả",
            categoryId = "c2",
            basePrice = 35000.0,
            imageUrl = "",
            sizes = defaultSizes,
            toppings = defaultToppings,
            recipe = listOf(
                RecipeItem("ing_oolong_tea", "Trà ô long", 15.0),
                RecipeItem("ing_peach", "Đào ngâm", 0.2),
                RecipeItem("ing_sugar_syrup", "Đường nước", 20.0)
            ),
            isAvailable = true
        ),
        Product(
            productId = "p3",
            name = "Bạc xỉu",
            categoryId = "c1",
            basePrice = 30000.0,
            imageUrl = "",
            sizes = defaultSizes,
            toppings = emptyList(),
            recipe = listOf(
                RecipeItem("ing_coffee", "Cà phê hạt Arabica", 12.0),
                RecipeItem("ing_condensed_milk", "Sữa đặc", 25.0),
                RecipeItem("ing_fresh_milk", "Sữa tươi thanh trùng", 120.0)
            ),
            isAvailable = true
        ),
        Product(
            productId = "p4",
            name = "Matcha Latte",
            categoryId = "c4",
            basePrice = 42000.0,
            imageUrl = "",
            sizes = defaultSizes,
            toppings = defaultToppings,
            recipe = listOf(
                RecipeItem("ing_matcha", "Bột Matcha Nhật", 10.0),
                RecipeItem("ing_fresh_milk", "Sữa tươi thanh trùng", 150.0),
                RecipeItem("ing_sugar_syrup", "Đường nước", 15.0)
            ),
            isAvailable = true
        ),
        Product(
            productId = "p5",
            name = "Latte Vani (Hết nguyên liệu)",
            categoryId = "c1",
            basePrice = 45000.0,
            imageUrl = "",
            sizes = defaultSizes,
            toppings = emptyList(),
            recipe = listOf(
                RecipeItem("ing_coffee", "Cà phê hạt Arabica", 18.0),
                RecipeItem("ing_fresh_milk", "Sữa tươi thanh trùng", 150.0),
                RecipeItem("ing_vanilla_syrup", "Siro Vani", 15.0)
            ),
            isAvailable = false
        ),
        Product(
            productId = "p6",
            name = "Bánh Croissant bơ",
            categoryId = "c3",
            basePrice = 28000.0,
            imageUrl = "",
            sizes = emptyList(),
            toppings = emptyList(),
            recipe = emptyList(),
            isAvailable = true
        )
    )
}
