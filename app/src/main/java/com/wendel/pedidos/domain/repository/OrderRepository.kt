package com.wendel.pedidos.domain.repository

import com.wendel.pedidos.domain.model.Order
import com.wendel.pedidos.domain.model.PlaceOrderRequest
import com.wendel.pedidos.domain.model.PlaceOrderResult
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun observeOrders(): Flow<List<Order>>

    fun observeOrder(orderId: String): Flow<Order?>

    suspend fun placeOrder(request: PlaceOrderRequest): PlaceOrderResult

    /** Cancelación permitida solo en estados iniciales; la valida el backend. */
    suspend fun cancelOrder(orderId: String): Boolean
}
