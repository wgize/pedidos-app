package com.wendel.pedidos.domain.model

/**
 * Máquina de estados del pedido. Las transiciones las controla SIEMPRE el backend;
 * la app solo las observa y renderiza.
 */
enum class OrderStatus(val raw: String) {
    PENDING("PENDING"),
    ACCEPTED("ACCEPTED"),
    PREPARING("PREPARING"),
    READY("READY"),
    ASSIGNED("ASSIGNED"),
    PICKED_UP("PICKED_UP"),
    ON_THE_WAY("ON_THE_WAY"),
    DELIVERED("DELIVERED"),
    CANCELLED("CANCELLED"),
    ;

    val isCancellable: Boolean
        get() = this == PENDING || this == ACCEPTED

    val isTerminal: Boolean
        get() = this == DELIVERED || this == CANCELLED

    /** Etiqueta amigable para la UI. */
    val label: String
        get() = when (this) {
            PENDING -> "Pendiente"
            ACCEPTED -> "Aceptado"
            PREPARING -> "En preparación"
            READY -> "Listo"
            ASSIGNED -> "Repartidor asignado"
            PICKED_UP -> "Recogido"
            ON_THE_WAY -> "En camino"
            DELIVERED -> "Entregado"
            CANCELLED -> "Cancelado"
        }

    companion object {
        /** Secuencia normal de avance (sin CANCELLED). */
        val progression: List<OrderStatus>
            get() = entries.filter { it != CANCELLED }

        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: PENDING
    }
}
