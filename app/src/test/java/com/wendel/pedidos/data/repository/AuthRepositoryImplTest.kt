package com.wendel.pedidos.data.repository

import com.wendel.pedidos.core.common.session.SessionEvent
import com.wendel.pedidos.core.common.session.SessionEventBus
import com.wendel.pedidos.data.local.SessionStore
import com.wendel.pedidos.data.remote.api.AuthApi
import com.wendel.pedidos.domain.model.AuthFailure
import com.wendel.pedidos.domain.model.AuthResult
import com.wendel.pedidos.domain.model.Session
import com.wendel.pedidos.domain.model.User
import com.wendel.pedidos.domain.model.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AuthRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: AuthRepositoryImpl
    private lateinit var store: FakeSessionStore
    private val eventBus = SessionEventBus()

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val successJson = """
        {
          "access_token": "access-123",
          "refresh_token": "refresh-456",
          "user": {"id": "u1", "full_name": "Ana Perez", "email": "ana@test.com", "role": "CLIENT"}
        }
    """.trimIndent()

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        store = FakeSessionStore()
        repository = buildRepository(server.url("/").toString(), useMockBackend = false)
    }

    @After
    fun tearDown() {
        runCatching { server.close() }
    }

    private fun buildRepository(baseUrl: String, useMockBackend: Boolean): AuthRepositoryImpl {
        val api = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthApi::class.java)
        return AuthRepositoryImpl(
            authApi = api,
            sessionStore = store,
            sessionEventBus = eventBus,
            ioDispatcher = Dispatchers.Unconfined,
            useMockBackend = useMockBackend,
        )
    }

    @Test
    fun `login 200 guarda sesion y retorna autenticado`() = runBlocking {
        server.enqueue(MockResponse.Builder().code(200).body(successJson).build())

        val result = repository.login("ana@test.com", "12345678")

        assertTrue(result is AuthResult.Authenticated)
        assertEquals("access-123", store.saved?.accessToken)
        assertEquals("CLIENT", store.saved?.user?.role?.raw)
    }

    @Test
    fun `login 401 retorna credenciales invalidas`() = runBlocking {
        server.enqueue(
            MockResponse.Builder().code(401).body("""{"message":"bad credentials"}""").build(),
        )

        val result = repository.login("ana@test.com", "wrong-password")

        assertTrue(result is AuthResult.Failed)
        assertEquals(AuthFailure.InvalidCredentials, (result as AuthResult.Failed).failure)
    }

    @Test
    fun `login sin conexion retorna NetworkUnavailable`() = runBlocking {
        val deadUrl = server.url("/")
        server.close()

        val deadRepository = buildRepository(deadUrl.toString(), useMockBackend = false)

        val result = deadRepository.login("ana@test.com", "12345678")

        assertTrue(result is AuthResult.Failed)
        assertEquals(AuthFailure.NetworkUnavailable, (result as AuthResult.Failed).failure)
    }

    @Test
    fun `modo mock no llama al servidor y retorna sesion simulada`() = runBlocking {
        val mockRepository = buildRepository(server.url("/").toString(), useMockBackend = true)

        val result = mockRepository.login("demo@test.com", "12345678")

        assertTrue(result is AuthResult.Authenticated)
        assertEquals(0, server.requestCount)
        assertEquals("fake-access-token", store.saved?.accessToken)
    }

    @Test
    fun `logout limpia sesion y emite LoggedOut`() = runBlocking {
        store.save(Session(User("1", "Ana", "a@b.co", UserRole.CLIENT), "a", "r"))
        val collected = mutableListOf<SessionEvent>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            eventBus.events.collect { collected.add(it) }
        }

        repository.logout()
        Thread.sleep(200)

        assertEquals(null, runBlocking { store.getAccessToken() })
        assertTrue(collected.contains(SessionEvent.LoggedOut))
        job.cancel()
    }
}

private class FakeSessionStore : SessionStore {
    var saved: Session? = null
    private val state = MutableStateFlow<Session?>(null)

    override val sessionFlow: Flow<Session?> = state

    override suspend fun getAccessToken(): String? = state.value?.accessToken

    override suspend fun getRefreshToken(): String? = state.value?.refreshToken

    override suspend fun save(session: Session) {
        saved = session
        state.value = session
    }

    override suspend fun updateTokens(accessToken: String, refreshToken: String) {
        state.value = state.value?.copy(accessToken = accessToken, refreshToken = refreshToken)
        saved = state.value
    }

    override suspend fun clear() {
        saved = null
        state.value = null
    }
}
