package com.wendel.pedidos.domain.model

data class Session(
    val user: User,
    val accessToken: String,
    val refreshToken: String,
)
