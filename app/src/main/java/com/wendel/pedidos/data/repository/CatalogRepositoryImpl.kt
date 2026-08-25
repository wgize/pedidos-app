package com.wendel.pedidos.data.repository

import androidx.room.withTransaction
import com.wendel.pedidos.core.common.Resource
import com.wendel.pedidos.core.common.dispatchers.IoDispatcher
import com.wendel.pedidos.data.local.db.TransactionRunner
import com.wendel.pedidos.data.local.db.catalog.CategoryBaseDao
import com.wendel.pedidos.data.local.db.catalog.ProductBaseDao
import com.wendel.pedidos.data.local.db.catalog.RestaurantBaseDao
import com.wendel.pedidos.data.remote.datasource.CatalogRemoteDataSource
import com.wendel.pedidos.data.remote.dto.toDomain
import com.wendel.pedidos.data.remote.dto.toEntity
import com.wendel.pedidos.domain.model.Category
import com.wendel.pedidos.domain.model.Product
import com.wendel.pedidos.domain.model.Restaurant
import com.wendel.pedidos.domain.repository.CatalogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room es el Source of Truth: la UI siempre observa el cache local y `refresh()`
 * sincroniza desde la fuente remota (mock hoy, NestJS mañana).
 */
@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val remote: CatalogRemoteDataSource,
    private val transactionRunner: TransactionRunner,
    private val categoryDao: CategoryBaseDao,
    private val restaurantDao: RestaurantBaseDao,
    private val productDao: ProductBaseDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CatalogRepository {

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeRestaurants(): Flow<List<Restaurant>> =
        combine(restaurantDao.observeAll(), categoryDao.observeAll()) { restaurants, categories ->
            val labelsById = categories.associate { it.id to it.label }
            restaurants.map { it.toDomain(labelsById) }
        }

    override fun observeRestaurant(id: String): Flow<Restaurant?> =
        combine(
            restaurantDao.observeById(id),
            categoryDao.observeAll(),
        ) { restaurant, categories ->
            restaurant?.toDomain(categories.associate { it.id to it.label })
        }

    override fun observeProducts(restaurantId: String): Flow<List<Product>> =
        productDao.observeByRestaurant(restaurantId).map { list -> list.map { it.toDomain() } }

    override suspend fun refresh(): Resource<Unit> =
        try {
            withContext(ioDispatcher) {
                val categories = remote.getCategories()
                val restaurants = remote.getRestaurants()
                val products = remote.getProducts()

                transactionRunner.inTransaction {
                    categoryDao.upsertAll(categories.map { it.toEntity() })
                    restaurantDao.upsertAll(restaurants.map { it.toEntity() })
                    productDao.upsertAll(products.map { it.toEntity() })
                }
            }
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Resource.Error("Sin conexión. Verifica tu internet.")
        } catch (e: Exception) {
            Resource.Error("No pudimos actualizar el catálogo. Intenta de nuevo.")
        }
}
