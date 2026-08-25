package com.wendel.pedidos.core.network

import javax.inject.Qualifier

/**
 * Marca el OkHttpClient/Retrofit/AuthApi usados SOLO para refrescar tokens
 * (sin AuthInterceptor ni TokenAuthenticator, evita recursión).
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshClient
