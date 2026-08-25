package com.wendel.pedidos.data.local.db.cart

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val restaurantId: String,
    val restaurantName: String,
    val productName: String,
    val unitPrice: Double,
    val imageUrl: String,
    val quantity: Int,
)
