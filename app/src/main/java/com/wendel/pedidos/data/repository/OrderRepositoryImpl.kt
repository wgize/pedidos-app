package com.wendel.pedidos.data.repository

import com.wendel.pedidos.core.common.di.ApplicationScope
import com.wendel.pedidos.core.common.dispatchers.IoDispatcher
import com.wendel.pedidos.data.local.db.TransactionRunner
import com.wendel.pedidos.data.local.db.order.OrderBaseDao
import com.wendel.pedidos.data.local.db.order.OrderEntity
import com.wendel.pedidos.data.local.db.order.OrderItemEntity
import com.wendel.pedidos.data.remote.datasource.OrderRemoteDataSource
import com.wendel.pedidos.data.remote.dto.toDomain
import com.wendel.pedidos.data.remote.dto.toDto
import com.wendel.pedidos.domain.model.Order
import com.wendel.pedidos.domain.model.PlaceOrderRequest
import com.wendel.pedidos.domain.model.PlaceOrderResult
import com.wendel.pedidos.domain.repository.CartRepository
import com.wendel.pedidos.domain.repository.OrderRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val remote: OrderRemoteDataSource,
    private val orderDao: OrderBaseDao,
    private val cartRepository: CartRepository,
    private val transactionRunner: TransactionRunner,
    @ApplicationScope appScope: CoroutineScope,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : OrderRepository {

    init {
        // El "servidor" (mock hoy, WebSocket mañana) emite cambios de estado; se persisten
        // en Room y la UI se actualiza reactivamente.
        appScope.launch {
            remote.statusUpdates.collect { update ->
                withContext(ioDispatcher) {
                    orderDao.updateStatus(update.orderId, update.status, update.timestamp)
                }
            }
        }
    }

    override fun observeOrders(): Flow<List<Order>> =
        combine(orderDao.observeAll(), orderDao.observeAllItems()) { orders, items ->
            orders.map { order ->
                order.toDomain(items.filter { it.orderId == order.id }.map { it.toDomain() })
            }
        }

    override fun observeOrder(orderId: String): Flow<Order?> =
        combine(
            orderDao.observeById(orderId),
            orderDao.observeAllItems(),
        ) { order, items ->
            order?.toDomain(items.filter { it.orderId == order.id }.map { it.toDomain() })
        }

    override suspend fun placeOrder(request: PlaceOrderRequest): PlaceOrderResult =
        try {
            withContext(ioDispatcher) {
                val dto = remote.createOrder(request.toDto())
                val order = dto.toDomain()
                transactionRunner.inTransaction {
                    orderDao.insertOrder(dto.toEntity())
                    orderDao.insertItems(dto.toItemEntities())
                }
                cartRepository.clear()
                PlaceOrderResult.Success(order)
            }
        } catch (e: IOException) {
            PlaceOrderResult.Error("Sin conexión. Verifica tu internet e intenta de nuevo.")
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            PlaceOrderResult.Error("No pudimos registrar tu pedido. Intenta de nuevo.")
        }

    override suspend fun cancelOrder(orderId: String): Boolean = withContext(ioDispatcher) {
        remote.cancelOrder(orderId)
    }
}

private fun com.wendel.pedidos.data.remote.dto.OrderDto.toEntity() = OrderEntity(
    id = id,
    code = code,
    restaurantId = restaurantId,
    restaurantName = restaurantName,
    subtotal = subtotal,
    deliveryFee = deliveryFee,
    total = total,
    status = status,
    addressLabel = addressLabel,
    addressLine = addressLine,
    paymentMethod = paymentMethod,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

private fun com.wendel.pedidos.data.remote.dto.OrderDto.toItemEntities() = items.map {
    OrderItemEntity(
        id = UUID.randomUUID().toString(),
        orderId = id,
        productId = it.productId,
        name = it.name,
        unitPrice = it.unitPrice,
        quantity = it.quantity,
    )
}

private fun OrderEntity.toDomain(items: List<com.wendel.pedidos.domain.model.OrderItem>): Order =
    Order(
        id = id,
        code = code,
        restaurantId = restaurantId,
        restaurantName = restaurantName,
        items = items,
        subtotal = subtotal,
        deliveryFee = deliveryFee,
        total = total,
        status = com.wendel.pedidos.domain.model.OrderStatus.fromRaw(status),
        addressLabel = addressLabel,
        addressLine = addressLine,
        paymentMethod = com.wendel.pedidos.domain.model.PaymentMethod.fromRaw(paymentMethod),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

private fun com.wendel.pedidos.data.local.db.order.OrderItemEntity.toDomain() =
    com.wendel.pedidos.domain.model.OrderItem(
        productId = productId,
        name = name,
        unitPrice = unitPrice,
        quantity = quantity,
    )
