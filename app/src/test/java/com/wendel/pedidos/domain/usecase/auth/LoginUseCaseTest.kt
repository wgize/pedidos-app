package com.wendel.pedidos.domain.usecase.auth

import com.wendel.pedidos.domain.model.AuthFailure
import com.wendel.pedidos.domain.model.AuthResult
import com.wendel.pedidos.domain.model.Session
import com.wendel.pedidos.domain.model.User
import com.wendel.pedidos.domain.model.UserRole
import com.wendel.pedidos.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var repository: FakeAuthRepository
    private lateinit var useCase: LoginUseCase

    @Before
    fun setUp() {
        repository = FakeAuthRepository()
        useCase = LoginUseCase(repository)
    }

    @Test
    fun `email invalido retorna InvalidEmail`() = runBlocking {
        val result = useCase("correo-invalido", "12345678")

        assertTrue(result is AuthResult.Failed)
        assertEquals(AuthFailure.InvalidEmail, (result as AuthResult.Failed).failure)
    }

    @Test
    fun `password corta retorna InvalidPassword`() = runBlocking {
        val result = useCase("test@example.com", "1234")

        assertTrue(result is AuthResult.Failed)
        assertEquals(AuthFailure.InvalidPassword, (result as AuthResult.Failed).failure)
    }

    @Test
    fun `datos validos delegan en el repositorio con email normalizado`() = runBlocking {
        val session = Session(
            user = User("1", "Test", "test@example.com", UserRole.CLIENT),
            accessToken = "token",
            refreshToken = "refresh",
        )
        repository.nextResult = AuthResult.Authenticated(session)

        val result = useCase("  test@example.com  ", "12345678")

        assertTrue(result is AuthResult.Authenticated)
        assertEquals("test@example.com", repository.lastEmail)
        assertEquals("12345678", repository.lastPassword)
    }

    private class FakeAuthRepository : AuthRepository {
        var nextResult: AuthResult = AuthResult.Failed(AuthFailure.InvalidCredentials)
        var lastEmail: String? = null
            private set
        var lastPassword: String? = null
            private set

        override val currentSession: Flow<Session?> = flowOf(null)

        override suspend fun login(email: String, password: String): AuthResult {
            lastEmail = email
            lastPassword = password
            return nextResult
        }

        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
        ): AuthResult = nextResult

        override suspend fun logout() = Unit
    }
}
