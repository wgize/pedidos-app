package com.wendel.pedidos.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object MainRoute

@Serializable
data object HomeTab

@Serializable
data object ExploreTab

@Serializable
data object OrdersTab

@Serializable
data object ProfileTab

@Serializable
data class RestaurantDetailRoute(val restaurantId: String)

@Serializable
data object CartRoute

@Serializable
data object CheckoutRoute

@Serializable
data class OrderDetailRoute(val orderId: String)
