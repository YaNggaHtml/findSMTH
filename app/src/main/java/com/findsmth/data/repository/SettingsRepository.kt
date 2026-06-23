package com.findsmth.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.findsmth.domain.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val API_KEY = stringPreferencesKey("gemini_api_key")
        val USE_CLOUD_AI = booleanPreferencesKey("use_cloud_ai")
        val LANGUAGE = stringPreferencesKey("language")
        val APP_THEME = stringPreferencesKey("app_theme")
        val SERVER_TOKEN = stringPreferencesKey("server_token")
        val SERVER_UID = stringPreferencesKey("server_uid")
        val SERVER_EMAIL = stringPreferencesKey("server_email")
    }

    /** Only the user's own key — never a shared developer key (safe for public release). */
    val apiKey: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.API_KEY]?.trim().orEmpty()
    }

    val useCloudAi: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.USE_CLOUD_AI] ?: false
    }

    val language: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE] ?: "ru"
    }

    suspend fun saveApiKey(key: String) {
        val normalized = key.replace(Regex("\\s+"), "").trim()
        context.dataStore.edit { prefs ->
            prefs[Keys.API_KEY] = normalized
        }
    }

    suspend fun setUseCloudAi(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_CLOUD_AI] = enabled
        }
    }

    suspend fun saveLanguage(language: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language
        }
    }

    val appTheme: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_THEME] ?: AppThemeMode.DARK.storageKey
    }

    suspend fun saveAppTheme(theme: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_THEME] = theme.storageKey
        }
    }

    val serverToken: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SERVER_TOKEN]?.trim().orEmpty()
    }

    suspend fun saveServerAuth(token: String, uid: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SERVER_TOKEN] = token.trim()
            prefs[Keys.SERVER_UID] = uid
            prefs[Keys.SERVER_EMAIL] = email.trim()
        }
    }

    suspend fun clearServerAuth() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SERVER_TOKEN)
            prefs.remove(Keys.SERVER_UID)
            prefs.remove(Keys.SERVER_EMAIL)
        }
    }
}
