package com.wendel.pedidos.domain.usecase.order

import com.wendel.pedidos.domain.model.Order
import com.wendel.pedidos.domain.model.PlaceOrderRequest
import com.wendel.pedidos.domain.model.PlaceOrderResult
import com.wendel.pedidos.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveOrdersUseCase @Inject constructor(
    private val orderRepository: OrderRepository,
) {
    operator fun invoke(): Flow<List<Order>> = orderRepository.observeOrders()
}

class ObserveOrderUseCase @Inject constructor(
    private val orderRepository: OrderRepository,
) {
    operator fun invoke(orderId: String): Flow<Order?> = orderRepository.observeOrder(orderId)
}

class PlaceOrderUseCase @Inject constructor(
    private val orderRepository: OrderRepository,
) {
    suspend operator fun invoke(request: PlaceOrderRequest): PlaceOrderResult =
        orderRepository.placeOrder(request)
}

class CancelOrderUseCase @Inject constructor(
    private val orderRepository: OrderRepository,
) {
    suspend operator fun invoke(orderId: String): Boolean =
        orderRepository.cancelOrder(orderId)
}
