package com.wendel.pedidos.domain.model

sealed interface AuthResult {
    data class Authenticated(val session: Session) : AuthResult
    data class Failed(val failure: AuthFailure) : AuthResult
}

sealed interface AuthFailure {
    data object InvalidEmail : AuthFailure
    data object InvalidPassword : AuthFailure
    data object InvalidFullName : AuthFailure
    data object InvalidCredentials : AuthFailure
    data object NetworkUnavailable : AuthFailure
    data class Unexpected(val message: String?) : AuthFailure
}
