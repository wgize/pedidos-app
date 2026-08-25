package com.wendel.pedidos.feature.auth

import com.wendel.pedidos.domain.model.AuthFailure

fun AuthFailure.userMessage(): String = when (this) {
    AuthFailure.InvalidEmail -> "El correo electrónico no es válido."
    AuthFailure.InvalidPassword -> "La contraseña debe tener al menos 8 caracteres."
    AuthFailure.InvalidFullName -> "El nombre es obligatorio (mínimo 3 caracteres)."
    AuthFailure.InvalidCredentials -> "Credenciales incorrectas."
    AuthFailure.NetworkUnavailable -> "Sin conexión. Verifica tu internet e intenta de nuevo."
    is AuthFailure.Unexpected -> message ?: "Ocurrió un error inesperado. Intenta de nuevo."
}
