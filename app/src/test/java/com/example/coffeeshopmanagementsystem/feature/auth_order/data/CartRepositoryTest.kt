package com.example.coffeeshopmanagementsystem.feature.auth_order.data

import com.example.coffeeshopmanagementsystem.core.model.Product
import org.junit.Assert.assertEquals
import org.junit.Test

class CartRepositoryTest {
    @Test
    fun productsWithoutIdsRemainSeparateCartItems() {
        val cart = CartRepository()
        cart.addItem(Product(name = "Cà phê sữa", categoryId = "coffee", basePrice = 15_000.0))
        cart.addItem(Product(name = "Bánh flan caramel", categoryId = "dessert", basePrice = 12_000.0))

        assertEquals(2, cart.cartItems.value.size)
        assertEquals(27_000.0, cart.cartItems.value.sumOf { it.totalPrice }, 0.0)
    }

    @Test
    fun addingSameProductIncreasesQuantityAndTotal() {
        val cart = CartRepository()
        val product = Product(productId = "coffee-1", name = "Cà phê sữa", basePrice = 15_000.0)

        cart.addItem(product)
        cart.addItem(product)

        assertEquals(1, cart.cartItems.value.size)
        assertEquals(2, cart.cartItems.value.single().quantity)
        assertEquals(30_000.0, cart.cartItems.value.single().totalPrice, 0.0)
    }
}
