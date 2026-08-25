package com.wendel.pedidos.domain.model

enum class UserRole(val raw: String) {
    CLIENT("CLIENT"),
    RESTAURANT("RESTAURANT"),
    DELIVERY("DELIVERY"),
    ADMIN("ADMIN"),
    ;

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: CLIENT
    }
}
