package com.wendel.pedidos.core.network

import com.wendel.pedidos.core.common.session.SessionEvent
import com.wendel.pedidos.core.common.session.SessionEventBus
import com.wendel.pedidos.data.local.SessionStore
import com.wendel.pedidos.data.remote.api.AuthApi
import com.wendel.pedidos.domain.model.Session
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class TokenAuthenticatorTest {

    private lateinit var server: MockWebServer
    private lateinit var store: FakeSessionStore
    private lateinit var client: OkHttpClient
    private val eventBus = SessionEventBus()

    private val refreshJson = """
        {
          "access_token": "new-access",
          "refresh_token": "new-refresh",
          "user": {"id": "u1", "full_name": "Ana", "email": "a@b.co", "role": "CLIENT"}
        }
    """.trimIndent()

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        store = FakeSessionStore()

        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        // API de refresh SIN interceptor/authenticator (como en producciÃ³n).
        val refreshApi = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthApi::class.java)

        val authenticator = TokenAuthenticator(store, refreshApi, eventBus)

        client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(store))
            .authenticator(authenticator)
            .build()
    }

    @After
    fun tearDown() {
        runCatching { server.close() }
    }

    @Test
    fun `401 refresca token y reintenta con el nuevo`() {
        store.populate("old-access", "old-refresh")
        server.enqueue(MockResponse.Builder().code(401).body("{}").build()) // petición original
        server.enqueue(MockResponse.Builder().code(200).body(refreshJson).build()) // refresh
        server.enqueue(MockResponse.Builder().code(200).body("ok").build()) // retry exitoso

        val response = client.newCall(request()).execute()

        assertEquals(200, response.code)
        assertEquals("new-access", runBlockingCompat { store.getAccessToken() })
        assertEquals(
            "Bearer old-access",
            server.takeRequest().headers["Authorization"],
        ) // petición original con token viejo
        server.takeRequest() // descartar la de refresh (sin Authorization)
        assertEquals(
            "Bearer new-access",
            server.takeRequest().headers["Authorization"],
        ) // retry con token renovado
    }

    @Test
    fun `refresh rechazado limpia sesion y emite SessionExpired`() {
        store.populate("old-access", "expired-refresh")
        val collected = mutableListOf<SessionEvent>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            eventBus.events.collect { collected.add(it) }
        }

        server.enqueue(MockResponse.Builder().code(401).body("{}").build()) // original
        server.enqueue(MockResponse.Builder().code(401).body("{}").build()) // refresh invÃ¡lido

        val response = client.newCall(request()).execute()

        assertEquals(401, response.code)
        assertEquals(null, runBlockingCompat { store.getAccessToken() })
        Thread.sleep(200)
        assertTrue(collected.contains(SessionEvent.SessionExpired))
        job.cancel()
    }

    @Test
    fun `token vigente distinto al fallido reintenta sin refrescar`() {
        // Simula que otro hilo refrescó mientras esta petición estaba en vuelo:
        // el store ya tiene el token nuevo, pero la petición salió con uno viejo
        // (un interceptor extra fuerza el header obsoleto después del AuthInterceptor).
        store.populate("already-refreshed", "r")
        val staleClient = client.newBuilder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("Authorization", "Bearer old-token")
                        .build(),
                )
            }
            .build()

        server.enqueue(MockResponse.Builder().code(401).body("{}").build())
        server.enqueue(MockResponse.Builder().code(200).body("ok").build())

        val response = staleClient.newCall(request()).execute()

        assertEquals(200, response.code)
        assertEquals(2, server.requestCount) // original + retry; NO hubo llamada a /auth/refresh
        assertEquals(
            "Bearer old-token",
            server.takeRequest().headers["Authorization"],
        ) // petición original con el token obsoleto
        assertEquals(
            "Bearer already-refreshed",
            server.takeRequest().headers["Authorization"],
        ) // retry con el token vigente del store, sin refrescar
    }

    private fun request(): Request =
        Request.Builder().url(server.url("/secure")).build()

    private fun <T> runBlockingCompat(block: suspend () -> T): T =
        kotlinx.coroutines.runBlocking { block() }
}

private class FakeSessionStore : SessionStore {
    private val state = MutableStateFlow<Session?>(null)

    override val sessionFlow: Flow<Session?> = state

    override suspend fun getAccessToken(): String? = state.value?.accessToken

    override suspend fun getRefreshToken(): String? = state.value?.refreshToken

    fun populate(access: String?, refresh: String?) {
        if (access == null || refresh == null) {
            state.value = null
        } else {
            state.value = Session(
                user = com.wendel.pedidos.domain.model.User("u1", "Ana", "a@b.co", com.wendel.pedidos.domain.model.UserRole.CLIENT),
                accessToken = access,
                refreshToken = refresh,
            )
        }
    }

    override suspend fun save(session: Session) {
        state.value = session
    }

    override suspend fun updateTokens(accessToken: String, refreshToken: String) {
        state.value = state.value?.copy(accessToken = accessToken, refreshToken = refreshToken)
    }

    override suspend fun clear() {
        state.value = null
    }
}
