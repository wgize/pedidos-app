package com.wendel.pedidos.domain.repository

import com.wendel.pedidos.domain.model.AuthResult
import com.wendel.pedidos.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentSession: Flow<Session?>

    suspend fun login(email: String, password: String): AuthResult

    suspend fun register(fullName: String, email: String, password: String): AuthResult

    suspend fun logout()
}
