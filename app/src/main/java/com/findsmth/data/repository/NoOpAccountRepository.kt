package com.findsmth.data.repository

import android.app.Activity
import com.findsmth.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf

class NoOpAccountRepository : AccountRepository {
    override val currentUser: Flow<User?> = flowOf(null)
    override val syncState: StateFlow<SyncState> = MutableStateFlow(SyncState()).asStateFlow()
    override fun currentUid(): String? = null

    override suspend fun signInWithGoogle(activity: Activity): AccountResult =
        AccountResult.Error(AccountError.FIREBASE_NOT_CONFIGURED)

    override suspend fun signInWithEmail(email: String, password: String): AccountResult =
        AccountResult.Error(AccountError.SERVER_NOT_CONFIGURED)

    override suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        handle: String
    ): AccountResult = AccountResult.Error(AccountError.SERVER_NOT_CONFIGURED)

    override suspend fun signOut() = Unit

    override suspend fun syncCollectionNow(): AccountResult =
        AccountResult.Error(AccountError.NOT_SIGNED_IN)
}
