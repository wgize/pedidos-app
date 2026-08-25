package com.wendel.pedidos.domain.repository

import com.wendel.pedidos.core.common.Resource
import com.wendel.pedidos.domain.model.Category
import com.wendel.pedidos.domain.model.Product
import com.wendel.pedidos.domain.model.Restaurant
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeCategories(): Flow<List<Category>>

    fun observeRestaurants(): Flow<List<Restaurant>>

    fun observeRestaurant(id: String): Flow<Restaurant?>

    fun observeProducts(restaurantId: String): Flow<List<Product>>

    suspend fun refresh(): Resource<Unit>
}
