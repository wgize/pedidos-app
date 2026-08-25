package com.wendel.pedidos.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.wendel.pedidos.data.local.SessionStore
import com.wendel.pedidos.domain.model.Session
import com.wendel.pedidos.domain.model.User
import com.wendel.pedidos.domain.model.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionStore: DataStore<Preferences> by preferencesDataStore(
    name = "pedidos_session",
)

@Singleton
class SessionDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : SessionStore {

    override val sessionFlow: Flow<Session?> = context.sessionStore.data.map { prefs ->
        val accessToken = prefs[KEY_ACCESS_TOKEN] ?: return@map null
        Session(
            user = User(
                id = prefs[KEY_USER_ID].orEmpty(),
                fullName = prefs[KEY_USER_NAME].orEmpty(),
                email = prefs[KEY_USER_EMAIL].orEmpty(),
                role = UserRole.fromRaw(prefs[KEY_ROLE]),
            ),
            accessToken = accessToken,
            refreshToken = prefs[KEY_REFRESH_TOKEN].orEmpty(),
        )
    }

    override suspend fun getAccessToken(): String? =
        context.sessionStore.data.first()[KEY_ACCESS_TOKEN]

    override suspend fun getRefreshToken(): String? =
        context.sessionStore.data.first()[KEY_REFRESH_TOKEN]

    override suspend fun save(session: Session) {
        context.sessionStore.edit { prefs ->
            prefs[KEY_USER_ID] = session.user.id
            prefs[KEY_USER_NAME] = session.user.fullName
            prefs[KEY_USER_EMAIL] = session.user.email
            prefs[KEY_ROLE] = session.user.role.raw
            prefs[KEY_ACCESS_TOKEN] = session.accessToken
            prefs[KEY_REFRESH_TOKEN] = session.refreshToken
        }
    }

    override suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.sessionStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
        }
    }

    override suspend fun clear() {
        context.sessionStore.edit { it.clear() }
    }

    private companion object {
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_ROLE = stringPreferencesKey("role")
        val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }
}
