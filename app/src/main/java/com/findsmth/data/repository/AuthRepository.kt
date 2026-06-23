package com.findsmth.data.repository

import com.findsmth.domain.model.User

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val code: AuthError) : AuthResult()
}

enum class AuthError {
    INVALID_EMAIL,
    PASSWORD_TOO_SHORT,
    PASSWORDS_MISMATCH,
    DISPLAY_NAME_EMPTY,
    EMAIL_ALREADY_EXISTS,
    INVALID_CREDENTIALS,
    NO_ACCOUNT
}

interface AuthRepository {
    val currentUser: kotlinx.coroutines.flow.Flow<User?>
    suspend fun register(displayName: String, email: String, password: String): AuthResult
    suspend fun login(email: String, password: String): AuthResult
    suspend fun logout()
}
