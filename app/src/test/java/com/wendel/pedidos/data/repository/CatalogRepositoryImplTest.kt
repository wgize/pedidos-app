package com.wendel.pedidos.data.repository

import com.wendel.pedidos.core.common.Resource
import com.wendel.pedidos.data.local.db.TransactionRunner
import com.wendel.pedidos.data.local.db.catalog.CategoryBaseDao
import com.wendel.pedidos.data.local.db.catalog.CategoryEntity
import com.wendel.pedidos.data.local.db.catalog.ProductBaseDao
import com.wendel.pedidos.data.local.db.catalog.ProductEntity
import com.wendel.pedidos.data.local.db.catalog.RestaurantBaseDao
import com.wendel.pedidos.data.local.db.catalog.RestaurantEntity
import com.wendel.pedidos.data.remote.datasource.CatalogRemoteDataSource
import com.wendel.pedidos.data.remote.dto.CategoryDto
import com.wendel.pedidos.data.remote.dto.ProductDto
import com.wendel.pedidos.data.remote.dto.RestaurantDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CatalogRepositoryImplTest {

    private lateinit var remote: FakeRemote
    private lateinit var categoryDao: FakeCategoryDao
    private lateinit var restaurantDao: FakeRestaurantDao
    private lateinit var productDao: FakeProductDao
    private lateinit var repository: CatalogRepositoryImpl

    @Before
    fun setUp() {
        remote = FakeRemote()
        categoryDao = FakeCategoryDao()
        restaurantDao = FakeRestaurantDao()
        productDao = FakeProductDao()
        repository = CatalogRepositoryImpl(
            remote = remote,
            transactionRunner = ImmediateTransactionRunner,
            categoryDao = categoryDao,
            restaurantDao = restaurantDao,
            productDao = productDao,
            ioDispatcher = Dispatchers.Unconfined,
        )
    }

    @Test
    fun `refresh guarda el catalogo en el cache local`() = runBlocking {
        val result = repository.refresh()

        assertTrue(result is Resource.Success)
        assertEquals(1, categoryDao.items.value.size)
        assertEquals(1, restaurantDao.items.value.size)
        assertEquals(1, productDao.items.value.size)
        assertEquals("hamburguesas", restaurantDao.items.value.first().categoryIds)
    }

    @Test
    fun `observeRestaurants mapea etiquetas de categorias`() = runBlocking {
        repository.refresh()

        val restaurants = repository.observeRestaurants().first()

        assertEquals(listOf("Hamburguesas"), restaurants.first().categoryLabels)
    }

    @Test
    fun `observeProducts mapea a dominio`() = runBlocking {
        repository.refresh()

        val products = repository.observeProducts("r1").first()

        assertEquals("Clásica", products.first().name)
        assertTrue(products.first().popular)
    }

    @Test
    fun `refresh con error de red retorna Error sin tocar el cache`() = runBlocking {
        val failingRepository = CatalogRepositoryImpl(
            remote = FailingRemote(),
            transactionRunner = ImmediateTransactionRunner,
            categoryDao = categoryDao,
            restaurantDao = restaurantDao,
            productDao = productDao,
            ioDispatcher = Dispatchers.Unconfined,
        )

        val result = failingRepository.refresh()

        assertTrue(result is Resource.Error)
        assertTrue(categoryDao.items.value.isEmpty())
    }
}

private object ImmediateTransactionRunner : TransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T = block()
}

private class FakeRemote : CatalogRemoteDataSource {
    override suspend fun getCategories() = listOf(
        CategoryDto("hamburguesas", "Hamburguesas", "🍔", 0xFFFFF0D6),
    )

    override suspend fun getRestaurants() = listOf(
        RestaurantDto(
            id = "r1",
            name = "Burger Bros",
            logoUrl = "",
            coverUrl = "",
            rating = 4.5,
            deliveryTimeMin = 15,
            deliveryTimeMax = 25,
            deliveryFee = 2000.0,
            distanceKm = 1.2,
            promoted = true,
            categoryIds = listOf("hamburguesas"),
        ),
    )

    override suspend fun getProducts() = listOf(
        ProductDto(
            id = "p1",
            restaurantId = "r1",
            section = "Hamburguesas",
            name = "Clásica",
            description = "Res y cheddar",
            price = 21900.0,
            imageUrl = "",
            popular = true,
        ),
    )
}

private class FailingRemote : CatalogRemoteDataSource {
    override suspend fun getCategories(): List<CategoryDto> = throw java.io.IOException("offline")
    override suspend fun getRestaurants(): List<RestaurantDto> = throw java.io.IOException("offline")
    override suspend fun getProducts(): List<ProductDto> = throw java.io.IOException("offline")
}

private class FakeCategoryDao : CategoryBaseDao {
    val items = MutableStateFlow<List<CategoryEntity>>(emptyList())
    override fun observeAll(): Flow<List<CategoryEntity>> = items
    override suspend fun upsertAll(items: List<CategoryEntity>) {
        this.items.value = (this.items.value.associateBy { it.id } + items.associateBy { it.id }).values.toList()
    }
}

private class FakeRestaurantDao : RestaurantBaseDao {
    val items = MutableStateFlow<List<RestaurantEntity>>(emptyList())
    override fun observeAll(): Flow<List<RestaurantEntity>> = items
    override fun observeById(id: String): Flow<RestaurantEntity?> =
        items.map { list -> list.firstOrNull { it.id == id } }
    override suspend fun upsertAll(items: List<RestaurantEntity>) {
        this.items.value = (this.items.value.associateBy { it.id } + items.associateBy { it.id }).values.toList()
    }
}

private class FakeProductDao : ProductBaseDao {
    val items = MutableStateFlow<List<ProductEntity>>(emptyList())
    override fun observeByRestaurant(restaurantId: String): Flow<List<ProductEntity>> =
        items.map { list -> list.filter { it.restaurantId == restaurantId } }
    override suspend fun upsertAll(items: List<ProductEntity>) {
        this.items.value = (this.items.value.associateBy { it.id } + items.associateBy { it.id }).values.toList()
    }
}
