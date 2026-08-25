package com.wendel.pedidos.core.network

class NetworkConfig(val debug: Boolean) {

    val baseUrl: String
        get() = if (debug) LOCAL_BASE_URL else PROD_BASE_URL

    companion object {
        // Emulador Android: 10.0.2.2 redirige al localhost del equipo de desarrollo.
        const val LOCAL_BASE_URL = "http://10.0.2.2:3000/api/v1/"

        // TODO(Fase backend): reemplazar por la URL real cuando exista el despliegue NestJS.
        const val PROD_BASE_URL = "https://api.pedidosapp.com/api/v1/"
    }
}
