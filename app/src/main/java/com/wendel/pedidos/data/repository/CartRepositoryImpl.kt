package com.wendel.pedidos.data.repository

import com.wendel.pedidos.core.common.dispatchers.IoDispatcher
import com.wendel.pedidos.data.local.db.cart.CartBaseDao
import com.wendel.pedidos.data.local.db.cart.CartItemEntity
import com.wendel.pedidos.data.local.db.catalog.RestaurantBaseDao
import com.wendel.pedidos.domain.model.Cart
import com.wendel.pedidos.domain.model.CartItem
import com.wendel.pedidos.domain.repository.CartRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartBaseDao,
    private val restaurantDao: RestaurantBaseDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CartRepository {

    override fun observeCart(): Flow<Cart> =
        combine(cartDao.observeAll(), restaurantDao.observeAll()) { items, restaurants ->
            val restaurantId = items.firstOrNull()?.restaurantId
            val restaurant = restaurants.firstOrNull { it.id == restaurantId }
            Cart(
                restaurantId = restaurantId,
                restaurantName = restaurant?.name ?: items.firstOrNull()?.restaurantName.orEmpty(),
                items = items.map { it.toDomain() },
                baseDeliveryFee = restaurant?.deliveryFee ?: 0.0,
            )
        }

    override suspend fun addItem(item: CartItem) = withContext(ioDispatcher) {
        val existing = cartDao.observeAll().first().firstOrNull { it.productId == item.productId }
        if (existing != null) {
            cartDao.upsert(existing.copy(quantity = existing.quantity + item.quantity))
        } else {
            cartDao.upsert(item.toEntity(enrichName(item)))
        }
    }

    override suspend fun replaceWithItem(item: CartItem) = withContext(ioDispatcher) {
        cartDao.clear()
        cartDao.upsert(item.toEntity(enrichName(item)))
    }

    override suspend fun changeQuantity(productId: String, delta: Int) = withContext(ioDispatcher) {
        val current = cartDao.observeAll().first()
            .firstOrNull { it.productId == productId } ?: return@withContext
        val newQuantity = current.quantity + delta
        if (newQuantity <= 0) {
            cartDao.delete(productId)
        } else {
            cartDao.upsert(current.copy(quantity = newQuantity))
        }
    }

    override suspend fun removeItem(productId: String) = withContext(ioDispatcher) {
        cartDao.delete(productId)
    }

    override suspend fun clear() = withContext(ioDispatcher) {
        cartDao.clear()
    }

    /** Completa el nombre del restaurante desde el catÃ¡logo local. */
    private suspend fun enrichName(item: CartItem): String =
        restaurantDao.observeAll().first()
            .firstOrNull { it.id == item.restaurantId }?.name ?: item.restaurantName

    private fun CartItem.toEntity(restaurantName: String) = CartItemEntity(
        productId = productId,
        restaurantId = restaurantId,
        restaurantName = restaurantName,
        productName = productName,
        unitPrice = unitPrice,
        imageUrl = imageUrl,
        quantity = quantity,
    )

    private fun CartItemEntity.toDomain() = CartItem(
        productId = productId,
        restaurantId = restaurantId,
        restaurantName = restaurantName,
        productName = productName,
        unitPrice = unitPrice,
        imageUrl = imageUrl,
        quantity = quantity,
    )
}
