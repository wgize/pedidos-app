package com.wendel.pedidos.domain.repository

import com.wendel.pedidos.domain.model.Cart
import com.wendel.pedidos.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCart(): Flow<Cart>

    /** Agrega un item; asume que ya se validó que el carrito es del mismo restaurante. */
    suspend fun addItem(item: CartItem)

    /** Vacía el carrito y agrega el item (cambio de restaurante). */
    suspend fun replaceWithItem(item: CartItem)

    /** Suma [delta] a la cantidad; si llega a 0 o menos, elimina el item. */
    suspend fun changeQuantity(productId: String, delta: Int)

    suspend fun removeItem(productId: String)

    suspend fun clear()
}
