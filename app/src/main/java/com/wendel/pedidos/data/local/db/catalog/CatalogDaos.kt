package com.wendel.pedidos.data.local.db.catalog

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Contrato sin dependencias de Room, testeable con fakes. */
interface CategoryBaseDao {
    fun observeAll(): Flow<List<CategoryEntity>>
    suspend fun upsertAll(items: List<CategoryEntity>)
}

interface RestaurantBaseDao {
    fun observeAll(): Flow<List<RestaurantEntity>>
    fun observeById(id: String): Flow<RestaurantEntity?>
    suspend fun upsertAll(items: List<RestaurantEntity>)
}

interface ProductBaseDao {
    fun observeByRestaurant(restaurantId: String): Flow<List<ProductEntity>>
    suspend fun upsertAll(items: List<ProductEntity>)
}

@Dao
abstract class CategoryDao : CategoryBaseDao {
    @Query("SELECT * FROM categories ORDER BY id")
    abstract override fun observeAll(): Flow<List<CategoryEntity>>

    @Upsert
    abstract override suspend fun upsertAll(items: List<CategoryEntity>)
}

@Dao
abstract class RestaurantDao : RestaurantBaseDao {
    @Query("SELECT * FROM restaurants ORDER BY promoted DESC, rating DESC")
    abstract override fun observeAll(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurants WHERE id = :id")
    abstract override fun observeById(id: String): Flow<RestaurantEntity?>

    @Upsert
    abstract override suspend fun upsertAll(items: List<RestaurantEntity>)
}

@Dao
abstract class ProductDao : ProductBaseDao {
    @Query("SELECT * FROM products WHERE restaurantId = :restaurantId ORDER BY section, name")
    abstract override fun observeByRestaurant(restaurantId: String): Flow<List<ProductEntity>>

    @Upsert
    abstract override suspend fun upsertAll(items: List<ProductEntity>)
}
