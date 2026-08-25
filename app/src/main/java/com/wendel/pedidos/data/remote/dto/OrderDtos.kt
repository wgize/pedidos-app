package com.wendel.pedidos.data.remote.dto

import com.wendel.pedidos.domain.model.DeliveryAddress
import com.wendel.pedidos.domain.model.Order
import com.wendel.pedidos.domain.model.OrderItem
import com.wendel.pedidos.domain.model.OrderStatus
import com.wendel.pedidos.domain.model.PaymentMethod
import com.wendel.pedidos.domain.model.PlaceOrderRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderItemDto(
    val productId: String,
    val name: String,
    val unitPrice: Double,
    val quantity: Int,
)

@Serializable
data class CreateOrderRequestDto(
    val restaurantId: String,
    val restaurantName: String,
    val items: List<OrderItemDto>,
    val subtotal: Double,
    @SerialName("delivery_fee") val deliveryFee: Double,
    val total: Double,
    @SerialName("address_label") val addressLabel: String,
    @SerialName("address_line") val addressLine: String,
    @SerialName("payment_method") val paymentMethod: String,
)

@Serializable
data class OrderDto(
    val id: String,
    val code: String,
    val restaurantId: String,
    val restaurantName: String,
    val items: List<OrderItemDto>,
    val subtotal: Double,
    @SerialName("delivery_fee") val deliveryFee: Double,
    val total: Double,
    val status: String,
    @SerialName("address_label") val addressLabel: String,
    @SerialName("address_line") val addressLine: String,
    @SerialName("payment_method") val paymentMethod: String,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
)

fun PlaceOrderRequest.toDto(): CreateOrderRequestDto = CreateOrderRequestDto(
    restaurantId = restaurantId,
    restaurantName = restaurantName,
    items = items.map {
        OrderItemDto(
            productId = it.productId,
            name = it.productName,
            unitPrice = it.unitPrice,
            quantity = it.quantity,
        )
    },
    subtotal = subtotal,
    deliveryFee = deliveryFee,
    total = total,
    addressLabel = address.label,
    addressLine = address.line,
    paymentMethod = paymentMethod.raw,
)

fun OrderDto.toDomain(): Order = Order(
    id = id,
    code = code,
    restaurantId = restaurantId,
    restaurantName = restaurantName,
    items = items.map {
        OrderItem(
            productId = it.productId,
            name = it.name,
            unitPrice = it.unitPrice,
            quantity = it.quantity,
        )
    },
    subtotal = subtotal,
    deliveryFee = deliveryFee,
    total = total,
    status = OrderStatus.fromRaw(status),
    addressLabel = addressLabel,
    addressLine = addressLine,
    paymentMethod = PaymentMethod.fromRaw(paymentMethod),
    createdAt = createdAt,
    updatedAt = updatedAt,
)
