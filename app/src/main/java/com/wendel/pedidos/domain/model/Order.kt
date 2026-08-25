package com.wendel.pedidos.domain.model

data class OrderItem(
    val productId: String,
    val name: String,
    val unitPrice: Double,
    val quantity: Int,
) {
    val lineTotal: Double get() = unitPrice * quantity
}

enum class PaymentMethod(val raw: String, val label: String, val available: Boolean) {
    CASH("CASH", "Efectivo", true),
    YAPE("YAPE", "Yape", false),
    CARD("CARD", "Tarjeta", false),
    ;

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: CASH
    }
}

data class DeliveryAddress(
    val id: String,
    val label: String,
    val line: String,
)

data class Order(
    val id: String,
    val code: String,
    val restaurantId: String,
    val restaurantName: String,
    val items: List<OrderItem>,
    val subtotal: Double,
    val deliveryFee: Double,
    val total: Double,
    val status: OrderStatus,
    val addressLabel: String,
    val addressLine: String,
    val paymentMethod: PaymentMethod,
    val createdAt: Long,
    val updatedAt: Long,
)

data class PlaceOrderRequest(
    val restaurantId: String,
    val restaurantName: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val deliveryFee: Double,
    val total: Double,
    val address: DeliveryAddress,
    val paymentMethod: PaymentMethod,
)

sealed interface PlaceOrderResult {
    data class Success(val order: Order) : PlaceOrderResult
    data class Error(val message: String) : PlaceOrderResult
}
