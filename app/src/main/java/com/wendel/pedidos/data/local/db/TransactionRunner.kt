package com.wendel.pedidos.data.local.db

import androidx.room.withTransaction
import javax.inject.Inject
import javax.inject.Singleton

/** Abstracción de transacción para poder testear los repositorios sin Room real. */
interface TransactionRunner {
    suspend fun <T> inTransaction(block: suspend () -> T): T
}

@Singleton
class RoomTransactionRunner @Inject constructor(
    private val database: PedidosDatabase,
) : TransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T =
        database.withTransaction { block() }
}
