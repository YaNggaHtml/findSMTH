package com.findsmth.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.findsmth.domain.model.User
import com.findsmth.util.PasswordHasher
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

class LocalAuthRepository(private val context: Context) : AuthRepository {

    private val gson = Gson()

    private object Keys {
        val USERS_JSON = stringPreferencesKey("users_json")
        val SESSION_EMAIL = stringPreferencesKey("session_email")
    }

    override val currentUser: Flow<User?> = context.authDataStore.data.map { prefs ->
        val email = prefs[Keys.SESSION_EMAIL]?.trim()?.lowercase().orEmpty()
        if (email.isEmpty()) return@map null
        loadUsers(prefs).find { it.email == email }?.toUser()
    }

    override suspend fun register(displayName: String, email: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        val name = displayName.trim()
        val pass = password.trim()

        if (name.isEmpty()) return AuthResult.Error(AuthError.DISPLAY_NAME_EMPTY)
        if (!isValidEmail(normalizedEmail)) return AuthResult.Error(AuthError.INVALID_EMAIL)
        if (pass.length < 6) return AuthResult.Error(AuthError.PASSWORD_TOO_SHORT)

        val prefs = context.authDataStore.data.first()
        val users = loadUsers(prefs).toMutableList()
        if (users.any { it.email == normalizedEmail }) {
            return AuthResult.Error(AuthError.EMAIL_ALREADY_EXISTS)
        }

        val account = StoredUser(
            email = normalizedEmail,
            displayName = name,
            passwordHash = PasswordHasher.hash(pass)
        )
        users.add(account)

        context.authDataStore.edit { stored ->
            stored[Keys.USERS_JSON] = gson.toJson(users)
            stored[Keys.SESSION_EMAIL] = normalizedEmail
        }

        return AuthResult.Success(account.toUser())
    }

    override suspend fun login(email: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        val pass = password.trim()

        if (!isValidEmail(normalizedEmail)) return AuthResult.Error(AuthError.INVALID_EMAIL)
        if (pass.isEmpty()) return AuthResult.Error(AuthError.INVALID_CREDENTIALS)

        val prefs = context.authDataStore.data.first()
        val users = loadUsers(prefs)
        val account = users.find { it.email == normalizedEmail }
            ?: return AuthResult.Error(AuthError.NO_ACCOUNT)

        if (!PasswordHasher.verify(pass, account.passwordHash)) {
            return AuthResult.Error(AuthError.INVALID_CREDENTIALS)
        }

        context.authDataStore.edit { stored ->
            stored[Keys.SESSION_EMAIL] = normalizedEmail
        }

        return AuthResult.Success(account.toUser())
    }

    override suspend fun logout() {
        context.authDataStore.edit { prefs ->
            prefs.remove(Keys.SESSION_EMAIL)
        }
    }

    private fun loadUsers(prefs: Preferences): List<StoredUser> {
        val json = prefs[Keys.USERS_JSON].orEmpty()
        if (json.isBlank()) return emptyList()
        return runCatching {
            val type = object : TypeToken<List<StoredUser>>() {}.type
            gson.fromJson<List<StoredUser>>(json, type)
        }.getOrDefault(emptyList())
    }

    private fun isValidEmail(email: String): Boolean =
        email.contains("@") && email.contains(".") && email.length >= 5

    private data class StoredUser(
        val email: String,
        val displayName: String,
        val passwordHash: String
    ) {
        fun toUser() = User(
            uid = email,
            email = email,
            displayName = displayName,
            provider = com.findsmth.domain.model.AuthProvider.LOCAL
        )
    }
}
