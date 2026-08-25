package com.wendel.pedidos.data.repository

import com.wendel.pedidos.data.local.db.TransactionRunner
import com.wendel.pedidos.data.local.db.order.OrderBaseDao
import com.wendel.pedidos.data.local.db.order.OrderEntity
import com.wendel.pedidos.data.local.db.order.OrderItemEntity
import com.wendel.pedidos.data.remote.datasource.OrderRemoteDataSource
import com.wendel.pedidos.data.remote.datasource.OrderStatusUpdate
import com.wendel.pedidos.data.remote.dto.CreateOrderRequestDto
import com.wendel.pedidos.data.remote.dto.OrderDto
import com.wendel.pedidos.domain.model.CartItem
import com.wendel.pedidos.domain.model.DeliveryAddress
import com.wendel.pedidos.domain.model.PaymentMethod
import com.wendel.pedidos.domain.model.PlaceOrderRequest
import com.wendel.pedidos.domain.model.PlaceOrderResult
import com.wendel.pedidos.domain.repository.CartRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderRepositoryImplTest {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @Test
    fun `placeOrder guarda pedido con items y limpia el carrito`() = runBlocking {
        val remote = FakeOrderRemote()
        val orderDao = FakeOrderDao()
        val cartRepo = FakeCartRepository()
        cartRepo.seed()
        val repository = OrderRepositoryImpl(
            remote = remote,
            orderDao = orderDao,
            cartRepository = cartRepo,
            transactionRunner = OrderTestRunner,
            appScope = appScope,
            ioDispatcher = Dispatchers.Unconfined,
        )

        val result = repository.placeOrder(fakeRequest())

        assertTrue(result is PlaceOrderResult.Success)
        assertEquals(1, orderDao.orders.value.size)
        assertEquals(2, orderDao.items.value.size)
        assertEquals("ABN-1234", (result as PlaceOrderResult.Success).order.code)
        assertTrue(cartRepo.cleared)
    }

    @Test
    fun `actualizacion de estado del servidor se persiste en Room`() = runBlocking {
        val remote = FakeOrderRemote()
        val orderDao = FakeOrderDao()
        val repository = OrderRepositoryImpl(
            remote = remote,
            orderDao = orderDao,
            cartRepository = FakeCartRepository(),
            transactionRunner = OrderTestRunner,
            appScope = appScope,
            ioDispatcher = Dispatchers.Unconfined,
        )
        repository.placeOrder(fakeRequest())
        val orderId = orderDao.orders.value.first().id

        remote.emitUpdate(orderId, "PREPARING")
        Thread.sleep(300)

        assertEquals("PREPARING", orderDao.orders.value.first().status)
    }

    private fun fakeRequest() = PlaceOrderRequest(
        restaurantId = "el-fogon",
        restaurantName = "PollerÃ­a El FogÃ³n",
        items = listOf(
            CartItem("p1", "el-fogon", "PollerÃ­a El FogÃ³n", "1/4 Pollo", 14.90, "", 2),
            CartItem("p2", "el-fogon", "PollerÃ­a El FogÃ³n", "Inca Kola", 3.50, "", 1),
        ),
        subtotal = 33.30,
        deliveryFee = 2.50,
        total = 35.80,
        address = DeliveryAddress("casa", "Casa", "Jr. Cusco 305, Bellavista"),
        paymentMethod = PaymentMethod.CASH,
    )

    private object OrderTestRunner : TransactionRunner {
        override suspend fun <T> inTransaction(block: suspend () -> T): T = block()
    }
}

private class FakeOrderRemote : OrderRemoteDataSource {
    val updates = MutableSharedFlow<OrderStatusUpdate>(extraBufferCapacity = 16)

    override val statusUpdates: SharedFlow<OrderStatusUpdate> = updates

    override suspend fun createOrder(request: CreateOrderRequestDto): OrderDto {
        val now = System.currentTimeMillis()
        return OrderDto(
            id = "order-1",
            code = "ABN-1234",
            restaurantId = request.restaurantId,
            restaurantName = request.restaurantName,
            items = request.items,
            subtotal = request.subtotal,
            deliveryFee = request.deliveryFee,
            total = request.total,
            status = "PENDING",
            addressLabel = request.addressLabel,
            addressLine = request.addressLine,
            paymentMethod = request.paymentMethod,
            createdAt = now,
            updatedAt = now,
        )
    }

    override suspend fun cancelOrder(orderId: String): Boolean {
        updates.emit(OrderStatusUpdate(orderId, "CANCELLED", System.currentTimeMillis()))
        return true
    }

    suspend fun emitUpdate(orderId: String, status: String) {
        updates.emit(OrderStatusUpdate(orderId, status, System.currentTimeMillis()))
    }
}

private class FakeOrderDao : OrderBaseDao {
    val orders = MutableStateFlow<List<OrderEntity>>(emptyList())
    val items = MutableStateFlow<List<OrderItemEntity>>(emptyList())

    override fun observeAll(): Flow<List<OrderEntity>> = orders
    override fun observeById(orderId: String): Flow<OrderEntity?> =
        orders.map { list -> list.firstOrNull { it.id == orderId } }

    override fun observeAllItems(): Flow<List<OrderItemEntity>> = items

    override suspend fun insertOrder(order: OrderEntity) {
        orders.value = orders.value.filterNot { it.id == order.id } + order
    }

    override suspend fun insertItems(items: List<OrderItemEntity>) {
        this.items.value = this.items.value + items
    }

    override suspend fun updateStatus(orderId: String, status: String, updatedAt: Long) {
        orders.value = orders.value.map {
            if (it.id == orderId) it.copy(status = status, updatedAt = updatedAt) else it
        }
    }

    override suspend fun findById(orderId: String): OrderEntity? =
        orders.value.firstOrNull { it.id == orderId }
}

private class FakeCartRepository : CartRepository {
    var cleared = false
    private val state = MutableStateFlow<List<CartItem>>(emptyList())

    fun seed() {
        state.value = listOf(
            CartItem("p1", "el-fogon", "PollerÃ­a El FogÃ³n", "1/4 Pollo", 14.90, "", 2),
        )
    }

    override fun observeCart() = state.map { items ->
        com.wendel.pedidos.domain.model.Cart(
            restaurantId = items.firstOrNull()?.restaurantId,
            items = items,
        )
    }

    override suspend fun addItem(item: CartItem) {
        state.value = state.value + item
    }

    override suspend fun replaceWithItem(item: CartItem) {
        state.value = listOf(item)
    }

    override suspend fun changeQuantity(productId: String, delta: Int) = Unit

    override suspend fun removeItem(productId: String) {
        state.value = state.value.filterNot { it.productId == productId }
    }

    override suspend fun clear() {
        cleared = true
        state.value = emptyList()
    }
}

