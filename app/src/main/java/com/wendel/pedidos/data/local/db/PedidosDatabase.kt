package com.wendel.pedidos.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wendel.pedidos.data.local.db.cart.CartDao
import com.wendel.pedidos.data.local.db.cart.CartItemEntity
import com.wendel.pedidos.data.local.db.catalog.CategoryEntity
import com.wendel.pedidos.data.local.db.catalog.ProductEntity
import com.wendel.pedidos.data.local.db.catalog.RestaurantEntity
import com.wendel.pedidos.data.local.db.order.OrderDao
import com.wendel.pedidos.data.local.db.order.OrderEntity
import com.wendel.pedidos.data.local.db.order.OrderItemEntity

@Database(
    entities = [
        CategoryEntity::class,
        RestaurantEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class PedidosDatabase : RoomDatabase() {
    abstract fun categoryDao(): com.wendel.pedidos.data.local.db.catalog.CategoryDao
    abstract fun restaurantDao(): com.wendel.pedidos.data.local.db.catalog.RestaurantDao
    abstract fun productDao(): com.wendel.pedidos.data.local.db.catalog.ProductDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao

    companion object {
        const val NAME = "pedidos.db"
    }
}
