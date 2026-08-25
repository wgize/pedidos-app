package com.wendel.pedidos.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderStatusTest {

    @Test
    fun `fromRaw mapea los nueve estados`() {
        assertEquals(OrderStatus.PENDING, OrderStatus.fromRaw("PENDING"))
        assertEquals(OrderStatus.ACCEPTED, OrderStatus.fromRaw("ACCEPTED"))
        assertEquals(OrderStatus.PREPARING, OrderStatus.fromRaw("PREPARING"))
        assertEquals(OrderStatus.READY, OrderStatus.fromRaw("READY"))
        assertEquals(OrderStatus.ASSIGNED, OrderStatus.fromRaw("ASSIGNED"))
        assertEquals(OrderStatus.PICKED_UP, OrderStatus.fromRaw("PICKED_UP"))
        assertEquals(OrderStatus.ON_THE_WAY, OrderStatus.fromRaw("ON_THE_WAY"))
        assertEquals(OrderStatus.DELIVERED, OrderStatus.fromRaw("DELIVERED"))
        assertEquals(OrderStatus.CANCELLED, OrderStatus.fromRaw("CANCELLED"))
    }

    @Test
    fun `fromRaw desconocido retorna PENDING`() {
        assertEquals(OrderStatus.PENDING, OrderStatus.fromRaw("OTRO"))
        assertEquals(OrderStatus.PENDING, OrderStatus.fromRaw(null))
    }

    @Test
    fun `solo PENDING y ACCEPTED son cancelables`() {
        assertTrue(OrderStatus.PENDING.isCancellable)
        assertTrue(OrderStatus.ACCEPTED.isCancellable)
        assertFalse(OrderStatus.PREPARING.isCancellable)
        assertFalse(OrderStatus.ON_THE_WAY.isCancellable)
        assertFalse(OrderStatus.DELIVERED.isCancellable)
    }

    @Test
    fun `progresion excluye CANCELLED y respeta el orden`() {
        val progression = OrderStatus.progression

        assertFalse(progression.contains(OrderStatus.CANCELLED))
        assertEquals(OrderStatus.PENDING, progression.first())
        assertEquals(OrderStatus.DELIVERED, progression.last())
        assertEquals(8, progression.size)
    }
}
