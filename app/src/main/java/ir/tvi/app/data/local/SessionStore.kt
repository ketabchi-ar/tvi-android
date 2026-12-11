package ir.tvi.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "tvi_session")

data class UserSession(
    val userId: String = "",
    val username: String = "",
    val jwtToken: String = "",
    val lang: String = "fa"
) {
    val isAuthenticated: Boolean
        get() = userId.isNotBlank() && jwtToken.isNotBlank()
}

class SessionStore(private val context: Context) {
    private val keyUserId = stringPreferencesKey("user_id")
    private val keyUsername = stringPreferencesKey("username")
    private val keyJwt = stringPreferencesKey("jwt_token")
    private val keyLang = stringPreferencesKey("app_lang")

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            userId = prefs[keyUserId] ?: "",
            username = prefs[keyUsername] ?: "",
            jwtToken = prefs[keyJwt] ?: "",
            lang = prefs[keyLang] ?: "fa"
        )
    }

    suspend fun saveSession(userId: String, username: String, jwtToken: String) {
        context.dataStore.edit { prefs ->
            prefs[keyUserId] = userId
            prefs[keyUsername] = username
            prefs[keyJwt] = jwtToken
        }
    }

    suspend fun updateUsername(username: String) {
        context.dataStore.edit { prefs ->
            prefs[keyUsername] = username
        }
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { prefs ->
            prefs[keyLang] = lang
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            val currentLang = prefs[keyLang] ?: "fa"
            prefs.clear()
            prefs[keyLang] = currentLang
        }
    }
}
