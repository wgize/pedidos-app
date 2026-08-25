package com.wendel.pedidos.domain.model

data class CartItem(
    val productId: String,
    val restaurantId: String,
    val restaurantName: String,
    val productName: String,
    val unitPrice: Double,
    val imageUrl: String,
    val quantity: Int,
) {
    val lineTotal: Double get() = unitPrice * quantity
}

data class Cart(
    val restaurantId: String? = null,
    val restaurantName: String = "",
    val items: List<CartItem> = emptyList(),
    val baseDeliveryFee: Double = 0.0,
) {
    val subtotal: Double get() = items.sumOf { it.lineTotal }

    val itemCount: Int get() = items.sumOf { it.quantity }

    val deliveryFee: Double
        get() = if (subtotal >= FREE_DELIVERY_THRESHOLD) 0.0 else baseDeliveryFee

    val total: Double get() = subtotal + deliveryFee

    val isEmpty: Boolean get() = items.isEmpty()

    companion object {
        /** Envío gratis desde S/ 30 de subtotal. */
        const val FREE_DELIVERY_THRESHOLD = 30.0
    }
}
