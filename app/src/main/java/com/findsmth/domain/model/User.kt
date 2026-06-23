package com.findsmth.domain.model

enum class AuthProvider {
    LOCAL,
    GOOGLE
}

data class User(
    val uid: String = "",
    val email: String,
    val displayName: String,
    val photoUrl: String = "",
    val provider: AuthProvider = AuthProvider.LOCAL
)
