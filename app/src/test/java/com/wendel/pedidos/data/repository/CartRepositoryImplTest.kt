package com.wendel.pedidos.data.repository

import com.wendel.pedidos.data.local.db.TransactionRunner
import com.wendel.pedidos.data.local.db.cart.CartBaseDao
import com.wendel.pedidos.data.local.db.cart.CartItemEntity
import com.wendel.pedidos.data.local.db.catalog.RestaurantBaseDao
import com.wendel.pedidos.data.local.db.catalog.RestaurantEntity
import com.wendel.pedidos.domain.model.CartItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class CartRepositoryImplTest {

    private lateinit var cartDao: FakeCartDao
    private lateinit var repository: CartRepositoryImpl

    @Before
    fun setUp() {
        cartDao = FakeCartDao()
        val restaurantDao = FakeCartRestaurantDao()
        repository = CartRepositoryImpl(
            cartDao = cartDao,
            restaurantDao = restaurantDao,
            ioDispatcher = Dispatchers.Unconfined,
        )
    }

    private fun item(productId: String, restaurantId: String = "r1", qty: Int = 1) = CartItem(
        productId = productId,
        restaurantId = restaurantId,
        restaurantName = "",
        productName = "Producto $productId",
        unitPrice = 14.90,
        imageUrl = "",
        quantity = qty,
    )

    @Test
    fun `addItem acumula cantidad del mismo producto`() = runBlocking {
        repository.addItem(item("p1"))
        repository.addItem(item("p1"))

        val cart = repository.observeCart().first()

        assertEquals(1, cart.items.size)
        assertEquals(2, cart.items.first().quantity)
        assertEquals("PollerÃ­a El FogÃ³n", cart.restaurantName)
    }

    @Test
    fun `replaceWithItem vacia y deja solo el nuevo`() = runBlocking {
        repository.addItem(item("p1"))
        repository.addItem(item("p2"))
        repository.replaceWithItem(item("x1", restaurantId = "r2"))

        val cart = repository.observeCart().first()

        assertEquals("r2", cart.restaurantId)
        assertEquals(listOf("x1"), cart.items.map { it.productId })
    }

    @Test
    fun `changeQuantity elimina el item al llegar a cero`() = runBlocking {
        repository.addItem(item("p1", qty = 1))

        repository.changeQuantity("p1", -1)

        val cart = repository.observeCart().first()
        assertNull(cart.items.firstOrNull())
    }

    @Test
    fun `clear elimina todo el carrito`() = runBlocking {
        repository.addItem(item("p1"))
        repository.addItem(item("p2"))

        repository.clear()

        val cart = repository.observeCart().first()
        assertNull(cart.restaurantId)
    }
}

private object CartTestRunner : TransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T = block()
}

private class FakeCartDao : CartBaseDao {
    val items = MutableStateFlow<List<CartItemEntity>>(emptyList())
    override fun observeAll(): Flow<List<CartItemEntity>> = items
    override suspend fun upsert(item: CartItemEntity) {
        items.value = items.value.filterNot { it.productId == item.productId } + item
    }

    override suspend fun upsertAll(items: List<CartItemEntity>) {
        items.forEach { upsert(it) }
    }

    override suspend fun delete(productId: String) {
        items.value = items.value.filterNot { it.productId == productId }
    }

    override suspend fun clear() {
        items.value = emptyList()
    }
}

private class FakeCartRestaurantDao : RestaurantBaseDao {
    private val restaurants = MutableStateFlow(
        listOf(
            RestaurantEntity(
                id = "r1",
                name = "PollerÃ­a El FogÃ³n",
                logoUrl = "",
                coverUrl = "",
                rating = 4.7,
                deliveryTimeMin = 15,
                deliveryTimeMax = 25,
                deliveryFee = 2.50,
                distanceKm = 1.2,
                promoted = true,
                categoryIds = "pollerias",
            ),
        ),
    )

    override fun observeAll(): Flow<List<RestaurantEntity>> = restaurants

    override fun observeById(id: String): Flow<RestaurantEntity?> =
        restaurants.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun upsertAll(items: List<RestaurantEntity>) {
        restaurants.value = items
    }
}
