package com.wendel.pedidos.domain.model

data class Product(
    val id: String,
    val restaurantId: String,
    val section: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val popular: Boolean,
)
