package com.wendel.pedidos.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UserRoleTest {

    @Test
    fun `fromRaw mapea roles conocidos`() {
        assertEquals(UserRole.CLIENT, UserRole.fromRaw("CLIENT"))
        assertEquals(UserRole.RESTAURANT, UserRole.fromRaw("RESTAURANT"))
        assertEquals(UserRole.DELIVERY, UserRole.fromRaw("DELIVERY"))
        assertEquals(UserRole.ADMIN, UserRole.fromRaw("ADMIN"))
    }

    @Test
    fun `fromRaw ignora mayusculas y minusculas`() {
        assertEquals(UserRole.DELIVERY, UserRole.fromRaw("delivery"))
    }

    @Test
    fun `fromRaw retorna CLIENT para valores desconocidos o nulos`() {
        assertEquals(UserRole.CLIENT, UserRole.fromRaw("DESCONOCIDO"))
        assertEquals(UserRole.CLIENT, UserRole.fromRaw(null))
    }
}
