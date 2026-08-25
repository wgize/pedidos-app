package com.wendel.pedidos.data.remote.datasource

import com.wendel.pedidos.data.remote.dto.CreateOrderRequestDto
import com.wendel.pedidos.data.remote.dto.OrderDto
import kotlinx.coroutines.flow.SharedFlow

interface OrderRemoteDataSource {
    /** Actualizaciones de estado emitidas por el "servidor" (hoy mock, mañana WebSocket). */
    val statusUpdates: SharedFlow<OrderStatusUpdate>

    suspend fun createOrder(request: CreateOrderRequestDto): OrderDto

    suspend fun cancelOrder(orderId: String): Boolean
}

data class OrderStatusUpdate(
    val orderId: String,
    val status: String,
    val timestamp: Long,
)
