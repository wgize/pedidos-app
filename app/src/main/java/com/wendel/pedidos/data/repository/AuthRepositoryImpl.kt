package com.wendel.pedidos.data.repository

import com.wendel.pedidos.core.common.dispatchers.IoDispatcher
import com.wendel.pedidos.core.common.session.SessionEvent
import com.wendel.pedidos.core.common.session.SessionEventBus
import com.wendel.pedidos.data.local.SessionStore
import com.wendel.pedidos.data.remote.api.AuthApi
import com.wendel.pedidos.data.remote.dto.LoginRequestDto
import com.wendel.pedidos.data.remote.dto.RefreshRequestDto
import com.wendel.pedidos.data.remote.dto.RegisterRequestDto
import com.wendel.pedidos.data.remote.dto.toDomain
import com.wendel.pedidos.domain.model.AuthFailure
import com.wendel.pedidos.domain.model.AuthResult
import com.wendel.pedidos.domain.model.Session
import com.wendel.pedidos.domain.model.User
import com.wendel.pedidos.domain.model.UserRole
import com.wendel.pedidos.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionStore: SessionStore,
    private val sessionEventBus: SessionEventBus,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val useMockBackend: Boolean,
) : AuthRepository {

    override val currentSession: Flow<Session?> = sessionStore.sessionFlow

    override suspend fun login(email: String, password: String): AuthResult =
        execute {
            if (useMockBackend) {
                // TODO(Fase backend NestJS): eliminar rama mock (USE_MOCK_BACKEND=false).
                fakeSession(email = email, role = UserRole.CLIENT)
            } else {
                authApi.login(LoginRequestDto(email, password)).toDomain()
            }
        }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
    ): AuthResult =
        execute {
            if (useMockBackend) {
                fakeSession(email = email, role = UserRole.CLIENT)
            } else {
                authApi.register(RegisterRequestDto(fullName, email, password)).toDomain()
            }
        }

    override suspend fun logout() = withContext(ioDispatcher) {
        sessionStore.clear()
        sessionEventBus.emit(SessionEvent.LoggedOut)
    }

    private suspend fun execute(remoteCall: suspend () -> Session): AuthResult =
        try {
            withContext(ioDispatcher) {
                val session = remoteCall()
                sessionStore.save(session)
                AuthResult.Authenticated(session)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            AuthResult.Failed(mapHttpException(e))
        } catch (e: IOException) {
            AuthResult.Failed(AuthFailure.NetworkUnavailable)
        } catch (e: Exception) {
            AuthResult.Failed(AuthFailure.Unexpected(e.message))
        }

    private fun mapHttpException(e: HttpException): AuthFailure = when (e.code()) {
        401, 403 -> AuthFailure.InvalidCredentials
        else -> AuthFailure.Unexpected("Error del servidor (${e.code()})")
    }

    // Sesión simulada mientras el backend NestJS no existe. Permite validar el flujo completo
    // UI -> ViewModel -> UseCase -> Repository de extremo a extremo.
    private suspend fun fakeSession(email: String, role: UserRole): Session {
        delay(FAKE_LATENCY_MS)
        return Session(
            user = User(id = "local-dev", fullName = "Usuario Demo", email = email, role = role),
            accessToken = "fake-access-token",
            refreshToken = "fake-refresh-token",
        )
    }

    private companion object {
        const val FAKE_LATENCY_MS = 300L
    }
}
