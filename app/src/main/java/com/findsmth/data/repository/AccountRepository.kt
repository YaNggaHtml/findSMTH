package com.findsmth.data.repository

import android.app.Activity
import com.findsmth.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed class AccountResult {
    data class Success(val user: User) : AccountResult()
    data class Error(val code: AccountError) : AccountResult()
}

enum class AccountError {
    FIREBASE_NOT_CONFIGURED,
    SERVER_NOT_CONFIGURED,
    GOOGLE_WEB_CLIENT_ID_MISSING,
    GOOGLE_SIGN_IN_FAILED,
    SIGN_IN_CANCELLED,
    NOT_SIGNED_IN,
    SYNC_FAILED,
    INVALID_CREDENTIALS,
    EMAIL_TAKEN,
    HANDLE_TAKEN,
    REGISTER_FAILED
}

enum class SyncStatus {
    IDLE,
    SYNCING,
    SUCCESS,
    ERROR
}

data class SyncState(
    val status: SyncStatus = SyncStatus.IDLE,
    val lastSyncedAt: Long? = null,
    val message: String? = null
)

interface AccountRepository {
    val currentUser: Flow<User?>
    val syncState: StateFlow<SyncState>
    fun currentUid(): String?
    suspend fun signInWithGoogle(activity: Activity): AccountResult
    suspend fun signInWithEmail(email: String, password: String): AccountResult
    suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        handle: String
    ): AccountResult
    suspend fun signOut()
    suspend fun syncCollectionNow(): AccountResult
}
