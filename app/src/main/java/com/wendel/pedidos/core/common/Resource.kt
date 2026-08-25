package com.wendel.pedidos.core.common

sealed interface Resource<out T> {
    data object Loading : Resource<Nothing>
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val message: String? = null, val cause: Throwable? = null) : Resource<Nothing>

    val dataOrNull: T?
        get() = (this as? Success)?.data
}
