package com.wendel.pedidos.data.local.db.cart

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

interface CartBaseDao {
    fun observeAll(): Flow<List<CartItemEntity>>
    suspend fun upsert(item: CartItemEntity)
    suspend fun upsertAll(items: List<CartItemEntity>)
    suspend fun delete(productId: String)
    suspend fun clear()
}

@Dao
abstract class CartDao : CartBaseDao {
    @Query("SELECT * FROM cart_items")
    abstract override fun observeAll(): Flow<List<CartItemEntity>>

    @Upsert
    abstract override suspend fun upsert(item: CartItemEntity)

    @Upsert
    abstract override suspend fun upsertAll(items: List<CartItemEntity>)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    abstract override suspend fun delete(productId: String)

    @Query("DELETE FROM cart_items")
    abstract override suspend fun clear()
}
