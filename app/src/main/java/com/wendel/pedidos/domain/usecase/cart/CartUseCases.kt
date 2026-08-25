package com.wendel.pedidos.domain.usecase.cart

import com.wendel.pedidos.domain.model.Cart
import com.wendel.pedidos.domain.model.CartItem
import com.wendel.pedidos.domain.model.Product
import com.wendel.pedidos.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCartUseCase @Inject constructor(
    private val cartRepository: CartRepository,
) {
    operator fun invoke(): Flow<Cart> = cartRepository.observeCart()
}

class AddToCartUseCase @Inject constructor(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(product: Product, quantity: Int, replaceExisting: Boolean) {
        val item = CartItem(
            productId = product.id,
            restaurantId = product.restaurantId,
            restaurantName = "",
            productName = product.name,
            unitPrice = product.price,
            imageUrl = product.imageUrl,
            quantity = quantity,
        )
        if (replaceExisting) {
            cartRepository.replaceWithItem(item)
        } else {
            cartRepository.addItem(item)
        }
    }
}

class ChangeCartItemQuantityUseCase @Inject constructor(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(productId: String, delta: Int) {
        cartRepository.changeQuantity(productId, delta)
    }
}

class RemoveFromCartUseCase @Inject constructor(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(productId: String) {
        cartRepository.removeItem(productId)
    }
}
