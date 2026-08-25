package com.wendel.pedidos.core.network.di

import com.wendel.pedidos.BuildConfig
import com.wendel.pedidos.core.network.AuthInterceptor
import com.wendel.pedidos.core.network.NetworkConfig
import com.wendel.pedidos.core.network.RefreshClient
import com.wendel.pedidos.core.network.TokenAuthenticator
import com.wendel.pedidos.data.remote.api.AuthApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshRetrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideNetworkConfig(): NetworkConfig = NetworkConfig(debug = BuildConfig.DEBUG)

    @Provides
    @Singleton
    fun provideUseMockBackend(): Boolean = BuildConfig.USE_MOCK_BACKEND

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun baseTimeouts(builder: OkHttpClient.Builder): OkHttpClient.Builder =
        builder
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private fun loggingInterceptor(config: NetworkConfig): HttpLoggingInterceptor? =
        if (config.debug) {
            HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        } else {
            null
        }

    /**
     * Cliente para refrescar tokens: SIN AuthInterceptor ni TokenAuthenticator,
     * para evitar recursión dentro del propio authenticator.
     */
    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshOkHttpClient(config: NetworkConfig): OkHttpClient {
        val builder = baseTimeouts(OkHttpClient.Builder())
        loggingInterceptor(config)?.let { builder.addInterceptor(it) }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideMainOkHttpClient(
        config: NetworkConfig,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient {
        val builder = baseTimeouts(OkHttpClient.Builder())
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
        loggingInterceptor(config)?.let { builder.addInterceptor(it) }
        return builder.build()
    }

    @Provides
    @Singleton
    @MainRetrofit
    fun provideMainRetrofit(
        client: OkHttpClient,
        json: Json,
        config: NetworkConfig,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(config.baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    @RefreshRetrofit
    fun provideRefreshRetrofit(
        @RefreshClient client: OkHttpClient,
        json: Json,
        config: NetworkConfig,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(config.baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    /** API usada por los repositorios (con interceptor de sesión). */
    @Provides
    @Singleton
    fun provideAuthApi(@MainRetrofit retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    /** API usada exclusivamente por [TokenAuthenticator] (sin interceptor de sesión). */
    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshAuthApi(@RefreshRetrofit retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)
}

private const val CONNECT_TIMEOUT_SECONDS = 15L
private const val READ_TIMEOUT_SECONDS = 20L
private const val WRITE_TIMEOUT_SECONDS = 20L
