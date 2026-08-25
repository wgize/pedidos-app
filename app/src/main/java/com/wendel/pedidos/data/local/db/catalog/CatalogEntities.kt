package com.wendel.pedidos.data.local.db.catalog

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val label: String,
    val emoji: String,
    val colorArgb: Long,
)

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoUrl: String,
    val coverUrl: String,
    val rating: Double,
    val deliveryTimeMin: Int,
    val deliveryTimeMax: Int,
    val deliveryFee: Double,
    val distanceKm: Double,
    val promoted: Boolean,
    /** Ids de categorías separados por coma. */
    val categoryIds: String,
)

@Entity(
    tableName = "products",
    indices = [Index("restaurantId")],
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val restaurantId: String,
    val section: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val popular: Boolean,
)
