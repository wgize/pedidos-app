package com.wendel.pedidos.domain.usecase.catalog

import com.wendel.pedidos.core.common.Resource
import com.wendel.pedidos.domain.model.Category
import com.wendel.pedidos.domain.model.Product
import com.wendel.pedidos.domain.model.Restaurant
import com.wendel.pedidos.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    operator fun invoke(): Flow<List<Category>> = catalogRepository.observeCategories()
}

class GetRestaurantsUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    operator fun invoke(): Flow<List<Restaurant>> = catalogRepository.observeRestaurants()
}

class GetRestaurantMenuUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    fun observeRestaurant(restaurantId: String): Flow<Restaurant?> =
        catalogRepository.observeRestaurant(restaurantId)

    fun observeProducts(restaurantId: String): Flow<List<Product>> =
        catalogRepository.observeProducts(restaurantId)
}

class RefreshCatalogUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    suspend operator fun invoke(): Resource<Unit> = catalogRepository.refresh()
}
