package com.wendel.pedidos.core.network

import com.wendel.pedidos.core.common.session.SessionEvent
import com.wendel.pedidos.core.common.session.SessionEventBus
import com.wendel.pedidos.data.local.SessionStore
import com.wendel.pedidos.data.remote.api.AuthApi
import com.wendel.pedidos.data.remote.dto.RefreshRequestDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Renueva el access token ante un 401 y reintenta la petición original.
 * - Single-flight: si otro hilo ya refrescó, reintenta con el token nuevo sin volver a refrescar.
 * - Si el refresh token también expiró: limpia la sesión y emite [SessionEvent.SessionExpired].
 * Usa una instancia de [AuthApi] construida sobre un cliente SIN interceptor/authenticator
 * para evitar recursión.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionStore: SessionStore,
    @RefreshClient private val refreshApi: AuthApi,
    private val sessionEventBus: SessionEventBus,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= MAX_ATTEMPTS) return null

        synchronized(this) {
            val currentToken = runBlocking { sessionStore.getAccessToken() }
            val failedToken = response.request.header(AuthInterceptor.AUTHORIZATION_HEADER)
                ?.removePrefix(BEARER_PREFIX)

            // Otro hilo ya refrescó el token mientras este esperaba: reintentar con el actual.
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.newBuilder()
                    .header(AuthInterceptor.AUTHORIZATION_HEADER, "$BEARER_PREFIX$currentToken")
                    .build()
            }

            val refreshToken = runBlocking { sessionStore.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                forceLogout()
                return null
            }

            val refreshedSession = try {
                runBlocking { refreshApi.refresh(RefreshRequestDto(refreshToken)) }
            } catch (_: Exception) {
                null
            } ?: run {
                forceLogout()
                return null
            }

            runBlocking {
                sessionStore.updateTokens(
                    accessToken = refreshedSession.accessToken,
                    refreshToken = refreshedSession.refreshToken,
                )
            }

            return response.request.newBuilder()
                .header(
                    AuthInterceptor.AUTHORIZATION_HEADER,
                    "$BEARER_PREFIX${refreshedSession.accessToken}",
                )
                .build()
        }
    }

    private fun forceLogout() {
        runBlocking { sessionStore.clear() }
        sessionEventBus.emit(SessionEvent.SessionExpired)
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var priorResponse = response.priorResponse
        while (priorResponse != null) {
            count++
            priorResponse = priorResponse.priorResponse
        }
        return count
    }

    private companion object {
        const val MAX_ATTEMPTS = 2
        const val BEARER_PREFIX = "Bearer "
    }
}
