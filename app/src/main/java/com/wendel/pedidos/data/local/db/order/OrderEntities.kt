package com.wendel.pedidos.data.local.db.order

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val code: String,
    val restaurantId: String,
    val restaurantName: String,
    val subtotal: Double,
    val deliveryFee: Double,
    val total: Double,
    val status: String,
    val addressLabel: String,
    val addressLine: String,
    val paymentMethod: String,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "order_items",
    indices = [Index("orderId")],
)
data class OrderItemEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val productId: String,
    val name: String,
    val unitPrice: Double,
    val quantity: Int,
)
