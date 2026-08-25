package com.wendel.pedidos.data.remote.dto

import com.wendel.pedidos.data.local.db.catalog.CategoryEntity
import com.wendel.pedidos.data.local.db.catalog.ProductEntity
import com.wendel.pedidos.data.local.db.catalog.RestaurantEntity
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val id: String,
    val label: String,
    val emoji: String,
    val colorArgb: Long,
)

@Serializable
data class RestaurantDto(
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
    val categoryIds: List<String>,
)

@Serializable
data class ProductDto(
    val id: String,
    val restaurantId: String,
    val section: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val popular: Boolean = false,
)

fun CategoryDto.toEntity() = CategoryEntity(
    id = id, label = label, emoji = emoji, colorArgb = colorArgb,
)

fun CategoryEntity.toDomain() = com.wendel.pedidos.domain.model.Category(
    id = id, label = label, emoji = emoji, colorArgb = colorArgb,
)

fun RestaurantDto.toEntity() = RestaurantEntity(
    id = id,
    name = name,
    logoUrl = logoUrl,
    coverUrl = coverUrl,
    rating = rating,
    deliveryTimeMin = deliveryTimeMin,
    deliveryTimeMax = deliveryTimeMax,
    deliveryFee = deliveryFee,
    distanceKm = distanceKm,
    promoted = promoted,
    categoryIds = categoryIds.joinToString(SEPARATOR),
)

fun RestaurantEntity.toDomain(categoryLabelsById: Map<String, String>) =
    com.wendel.pedidos.domain.model.Restaurant(
        id = id,
        name = name,
        logoUrl = logoUrl,
        coverUrl = coverUrl,
        rating = rating,
        deliveryTimeMin = deliveryTimeMin,
        deliveryTimeMax = deliveryTimeMax,
        deliveryFee = deliveryFee,
        distanceKm = distanceKm,
        promoted = promoted,
        categoryLabels = categoryIds.split(SEPARATOR)
            .mapNotNull { categoryLabelsById[it] },
    )

fun ProductDto.toEntity() = ProductEntity(
    id = id,
    restaurantId = restaurantId,
    section = section,
    name = name,
    description = description,
    price = price,
    imageUrl = imageUrl,
    popular = popular,
)

fun ProductEntity.toDomain() = com.wendel.pedidos.domain.model.Product(
    id = id,
    restaurantId = restaurantId,
    section = section,
    name = name,
    description = description,
    price = price,
    imageUrl = imageUrl,
    popular = popular,
)

private const val SEPARATOR = ","
