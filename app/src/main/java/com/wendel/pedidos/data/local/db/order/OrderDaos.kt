package com.wendel.pedidos.data.local.db.order

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

interface OrderBaseDao {
    fun observeAll(): Flow<List<OrderEntity>>
    fun observeById(orderId: String): Flow<OrderEntity?>
    fun observeAllItems(): Flow<List<OrderItemEntity>>
    suspend fun insertOrder(order: OrderEntity)
    suspend fun insertItems(items: List<OrderItemEntity>)
    suspend fun updateStatus(orderId: String, status: String, updatedAt: Long)
    suspend fun findById(orderId: String): OrderEntity?
}

@Dao
abstract class OrderDao : OrderBaseDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    abstract override fun observeAll(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId")
    abstract override fun observeById(orderId: String): Flow<OrderEntity?>

    @Query("SELECT * FROM order_items")
    abstract override fun observeAllItems(): Flow<List<OrderItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract override suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract override suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("UPDATE orders SET status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    abstract override suspend fun updateStatus(orderId: String, status: String, updatedAt: Long)

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    abstract override suspend fun findById(orderId: String): OrderEntity?
}
