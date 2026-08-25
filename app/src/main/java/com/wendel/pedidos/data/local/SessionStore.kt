package com.wendel.pedidos.data.local

import com.wendel.pedidos.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionStore {
    val sessionFlow: Flow<Session?>

    suspend fun getAccessToken(): String?

    suspend fun getRefreshToken(): String?

    suspend fun save(session: Session)

    suspend fun updateTokens(accessToken: String, refreshToken: String)

    suspend fun clear()
}
