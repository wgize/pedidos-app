package com.wendel.pedidos.core.common.validation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun `emails validos`() {
        assertTrue(Validators.validateEmail("usuario@dominio.com"))
        assertTrue(Validators.validateEmail("  usuario.nombre+tag@sub.dominio.co  "))
    }

    @Test
    fun `emails invalidos`() {
        assertFalse(Validators.validateEmail(""))
        assertFalse(Validators.validateEmail("   "))
        assertFalse(Validators.validateEmail("sin-arroba.com"))
        assertFalse(Validators.validateEmail("usuario@dominio"))
        assertFalse(Validators.validateEmail("usuario@@dominio.com"))
    }

    @Test
    fun `password valida requiere longitud minima`() {
        assertTrue(Validators.validatePassword("12345678"))
        assertFalse(Validators.validatePassword("1234567"))
        assertFalse(Validators.validatePassword(""))
    }

    @Test
    fun `nombre completo requiere longitud minima`() {
        assertTrue(Validators.validateFullName("Ana"))
        assertFalse(Validators.validateFullName("An"))
    }
}
