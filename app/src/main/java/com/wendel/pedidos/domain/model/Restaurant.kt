package com.wendel.pedidos.domain.model

data class Restaurant(
    val id: String,
    val name: String,
    val logoUrl: String,
    val coverUrl: String,
    val rating: Double,
    val deliveryTimeMin: Int,
    val deliveryTimeMax: Int,
    val deliveryFee: Double,
    val distanceKm: Double,
    val promoted: Boolean,
    val categoryLabels: List<String>,
)
