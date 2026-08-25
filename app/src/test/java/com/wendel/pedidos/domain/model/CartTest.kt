package com.wendel.pedidos.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CartTest {

    private fun item(id: String, price: Double, qty: Int) = CartItem(
        productId = id,
        restaurantId = "r1",
        restaurantName = "Pollería El Fogón",
        productName = "Producto $id",
        unitPrice = price,
        imageUrl = "",
        quantity = qty,
    )

    @Test
    fun `subtotal y total se calculan correctamente`() {
        val cart = Cart(
            restaurantId = "r1",
            restaurantName = "Pollería El Fogón",
            items = listOf(item("p1", 14.90, 1), item("p2", 3.50, 1)),
            baseDeliveryFee = 2.50,
        )

        assertEquals(18.40, cart.subtotal, 0.001)
        assertEquals(2, cart.itemCount)
        assertEquals(2.50, cart.deliveryFee, 0.001)
        assertEquals(20.90, cart.total, 0.001)
    }

    @Test
    fun `envio gratis desde S30 de subtotal`() {
        val cart = Cart(
            restaurantId = "r1",
            items = listOf(item("p1", 45.90, 1)),
            baseDeliveryFee = 2.50,
        )

        assertEquals(0.0, cart.deliveryFee, 0.001)
        assertEquals(45.90, cart.total, 0.001)
    }

    @Test
    fun `lineTotal multiplica precio por cantidad`() {
        val line = item("p1", 14.90, 3)

        assertEquals(44.70, line.lineTotal, 0.001)
    }

    @Test
    fun `carrito vacio`() {
        val cart = Cart()

        assertTrue(cart.isEmpty)
        assertEquals(0.0, cart.total, 0.001)
        assertFalse(cart.deliveryFee > 0)
    }
}
