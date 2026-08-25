package com.wendel.pedidos.data.di

import com.wendel.pedidos.data.local.SessionStore
import com.wendel.pedidos.data.local.datastore.SessionDataStore
import com.wendel.pedidos.data.local.db.TransactionRunner
import com.wendel.pedidos.data.local.db.RoomTransactionRunner
import com.wendel.pedidos.data.remote.datasource.CatalogRemoteDataSource
import com.wendel.pedidos.data.remote.datasource.MockCatalogRemoteDataSource
import com.wendel.pedidos.data.remote.datasource.MockOrderRemoteDataSource
import com.wendel.pedidos.data.remote.datasource.OrderRemoteDataSource
import com.wendel.pedidos.data.repository.AuthRepositoryImpl
import com.wendel.pedidos.data.repository.CatalogRepositoryImpl
import com.wendel.pedidos.data.repository.CartRepositoryImpl
import com.wendel.pedidos.data.repository.OrderRepositoryImpl
import com.wendel.pedidos.domain.repository.AuthRepository
import com.wendel.pedidos.domain.repository.CatalogRepository
import com.wendel.pedidos.domain.repository.CartRepository
import com.wendel.pedidos.domain.repository.OrderRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSessionStore(impl: SessionDataStore): SessionStore

    @Binds
    @Singleton
    abstract fun bindTransactionRunner(impl: RoomTransactionRunner): TransactionRunner

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository

    // TODO(Fase backend NestJS): reemplazar por la implementación con Retrofit.
    @Binds
    @Singleton
    abstract fun bindCatalogRemoteDataSource(
        impl: MockCatalogRemoteDataSource,
    ): CatalogRemoteDataSource

    // TODO(Fase 7 - WebSockets): reemplazar por la implementación contra NestJS.
    @Binds
    @Singleton
    abstract fun bindOrderRemoteDataSource(
        impl: MockOrderRemoteDataSource,
    ): OrderRemoteDataSource
}
