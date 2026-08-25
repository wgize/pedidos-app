package com.wendel.pedidos.domain.usecase.auth

import com.wendel.pedidos.core.common.validation.Validators
import com.wendel.pedidos.domain.model.AuthFailure
import com.wendel.pedidos.domain.model.AuthResult
import com.wendel.pedidos.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        if (!Validators.validateEmail(email)) return AuthResult.Failed(AuthFailure.InvalidEmail)
        if (!Validators.validatePassword(password)) return AuthResult.Failed(AuthFailure.InvalidPassword)
        return authRepository.login(email = email.trim(), password = password)
    }
}
