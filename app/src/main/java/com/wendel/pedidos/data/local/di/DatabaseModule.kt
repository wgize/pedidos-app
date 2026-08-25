package com.wendel.pedidos.data.local.di

import android.content.Context
import androidx.room.Room
import com.wendel.pedidos.data.local.db.PedidosDatabase
import com.wendel.pedidos.data.local.db.cart.CartBaseDao
import com.wendel.pedidos.data.local.db.catalog.CategoryBaseDao
import com.wendel.pedidos.data.local.db.catalog.CategoryDao
import com.wendel.pedidos.data.local.db.catalog.ProductBaseDao
import com.wendel.pedidos.data.local.db.catalog.ProductDao
import com.wendel.pedidos.data.local.db.catalog.RestaurantBaseDao
import com.wendel.pedidos.data.local.db.catalog.RestaurantDao
import com.wendel.pedidos.data.local.db.order.OrderBaseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PedidosDatabase =
        Room.databaseBuilder(context, PedidosDatabase::class.java, PedidosDatabase.NAME)
            // TODO(dev): migraciones reales cuando el esquema se estabilice (post-MVP).
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideCategoryDao(db: PedidosDatabase): CategoryBaseDao = db.categoryDao()

    @Provides
    fun provideRestaurantDao(db: PedidosDatabase): RestaurantBaseDao = db.restaurantDao()

    @Provides
    fun provideProductDao(db: PedidosDatabase): ProductBaseDao = db.productDao()

    @Provides
    fun provideCartDao(db: PedidosDatabase): CartBaseDao = db.cartDao()

    @Provides
    fun provideOrderDao(db: PedidosDatabase): OrderBaseDao = db.orderDao()
}
