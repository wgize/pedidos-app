package com.wendel.pedidos.data.remote.datasource

import com.wendel.pedidos.data.remote.dto.CreateOrderRequestDto
import com.wendel.pedidos.data.remote.dto.OrderDto
import com.wendel.pedidos.domain.model.OrderStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock del backend de pedidos: crea el pedido con código y SIMULA el avance de
 * estados (PENDING -> ... -> DELIVERED) con retrasos, emitiendo actualizaciones
 * por [statusUpdates]. Cuando exista el NestJS + WebSockets (Fase 7), esta clase
 * se reemplaza por la implementación real sin tocar repositorios ni UI.
 */
@Singleton
class MockOrderRemoteDataSource @Inject constructor(
    @com.wendel.pedidos.core.common.di.ApplicationScope private val appScope: CoroutineScope,
) : OrderRemoteDataSource {

    private val _statusUpdates = MutableSharedFlow<OrderStatusUpdate>(extraBufferCapacity = 32)
    override val statusUpdates: SharedFlow<OrderStatusUpdate> = _statusUpdates.asSharedFlow()

    private val simulators = mutableMapOf<String, Job>()
    private val cancelled = mutableSetOf<String>()

    override suspend fun createOrder(request: CreateOrderRequestDto): OrderDto {
        delay(CREATE_LATENCY_MS)
        val now = System.currentTimeMillis()
        val order = OrderDto(
            id = UUID.randomUUID().toString(),
            code = "ABN-" + (1000..9999).random(),
            restaurantId = request.restaurantId,
            restaurantName = request.restaurantName,
            items = request.items,
            subtotal = request.subtotal,
            deliveryFee = request.deliveryFee,
            total = request.total,
            status = OrderStatus.PENDING.raw,
            addressLabel = request.addressLabel,
            addressLine = request.addressLine,
            paymentMethod = request.paymentMethod,
            createdAt = now,
            updatedAt = now,
        )
        startSimulation(order.id)
        return order
    }

    override suspend fun cancelOrder(orderId: String): Boolean {
        delay(CANCEL_LATENCY_MS)
        synchronized(this) {
            simulators.remove(orderId)?.cancel()
            cancelled.add(orderId)
        }
        _statusUpdates.emit(OrderStatusUpdate(orderId, OrderStatus.CANCELLED.raw, System.currentTimeMillis()))
        return true
    }

    private fun startSimulation(orderId: String) {
        val job = appScope.launch {
            var previous = OrderStatus.PENDING
            for (next in OrderStatus.progression.drop(1)) {
                delay(transitionDelay(previous))
                synchronized(this@MockOrderRemoteDataSource) {
                    if (cancelled.contains(orderId)) return@launch
                }
                _statusUpdates.emit(
                    OrderStatusUpdate(orderId, next.raw, System.currentTimeMillis()),
                )
                previous = next
            }
            synchronized(this@MockOrderRemoteDataSource) { simulators.remove(orderId) }
        }
        synchronized(this) { simulators[orderId] = job }
    }

    private fun transitionDelay(from: OrderStatus): Long = when (from) {
        OrderStatus.PENDING -> 4_000L      // el restaurante acepta
        OrderStatus.ACCEPTED -> 10_000L    // cocina
        OrderStatus.PREPARING -> 8_000L
        OrderStatus.READY -> 6_000L        // asigna repartidor
        OrderStatus.ASSIGNED -> 6_000L
        OrderStatus.PICKED_UP -> 8_000L
        OrderStatus.ON_THE_WAY -> 12_000L  // llega a destino
        else -> 0L
    }

    private companion object {
        const val CREATE_LATENCY_MS = 900L
        const val CANCEL_LATENCY_MS = 400L
    }
}
