package com.retailbanking.retailbanking.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.retailbanking.retailbanking.domain.model.UserSession
import com.retailbanking.retailbanking.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "retailbank_mock_session",
)

class DataStoreSessionRepository(
    private val context: Context,
) : SessionRepository {

    override val sessionFlow: Flow<UserSession> = context.sessionDataStore.data.map { prefs ->
        UserSession(
            isLoggedIn = prefs[KEY_IS_LOGGED_IN] ?: false,
            loginUsername = prefs[KEY_LOGIN_USERNAME].orEmpty(),
        )
    }

    override suspend fun saveSession(username: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_LOGIN_USERNAME] = username
        }
    }

    override suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs.remove(KEY_LOGIN_USERNAME)
        }
    }

    private companion object {
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_LOGIN_USERNAME = stringPreferencesKey("login_username")
    }
}
