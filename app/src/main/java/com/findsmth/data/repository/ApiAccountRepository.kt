package com.findsmth.data.repository

import android.app.Activity
import com.findsmth.data.remote.FindSMTHApiClient
import com.findsmth.data.remote.toServerUser
import com.findsmth.data.remote.ServerSession
import com.findsmth.data.remote.dto.AuthRequest
import com.findsmth.data.sync.CollectionSync
import com.findsmth.domain.model.AuthProvider
import com.findsmth.domain.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class ApiAccountRepository(
    private val apiClient: FindSMTHApiClient,
    private val settingsRepository: SettingsRepository,
    private val cloudSync: CollectionSync?
) : AccountRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: Flow<User?> = _currentUser.asStateFlow()

    private val _syncState = MutableStateFlow(SyncState())
    override val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    init {
        scope.launch { restoreSession() }
    }

    private suspend fun restoreSession() {
        val token = settingsRepository.serverToken.first()
        if (token.isBlank()) return
        ServerSession.token = token
        runCatching {
            val user = apiClient.api.me(apiClient.bearer(token))["user"]!!.toServerUser()
            _currentUser.value = user.copy(provider = AuthProvider.LOCAL)
        }.onFailure {
            settingsRepository.clearServerAuth()
        }
    }

    override fun currentUid(): String? = _currentUser.value?.uid

    override suspend fun signInWithGoogle(activity: Activity): AccountResult =
        AccountResult.Error(AccountError.GOOGLE_SIGN_IN_FAILED)

    override suspend fun signInWithEmail(email: String, password: String): AccountResult =
        withContext(Dispatchers.IO) {
            try {
                val response = apiClient.api.login(AuthRequest(email.trim(), password))
                persistAuth(response.token, response.user.toServerUser())
                syncAfterSignIn(response.user.uid)
                AccountResult.Success(_currentUser.value!!)
            } catch (_: Exception) {
                AccountResult.Error(AccountError.INVALID_CREDENTIALS)
            }
        }

    override suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        handle: String
    ): AccountResult = withContext(Dispatchers.IO) {
        try {
            val response = apiClient.api.register(
                AuthRequest(
                    email = email.trim(),
                    password = password,
                    displayName = displayName.trim(),
                    handle = handle.trim().ifBlank { null }
                )
            )
            persistAuth(response.token, response.user.toServerUser())
            syncAfterSignIn(response.user.uid)
            AccountResult.Success(_currentUser.value!!)
        } catch (e: HttpException) {
            when (e.code()) {
                409 -> AccountResult.Error(AccountError.EMAIL_TAKEN)
                else -> AccountResult.Error(AccountError.REGISTER_FAILED)
            }
        } catch (_: Exception) {
            AccountResult.Error(AccountError.REGISTER_FAILED)
        }
    }

    override suspend fun signOut() {
        ServerSession.token = null
        settingsRepository.clearServerAuth()
        _currentUser.value = null
        _syncState.value = SyncState()
    }

    override suspend fun syncCollectionNow(): AccountResult {
        val uid = currentUid() ?: return AccountResult.Error(AccountError.NOT_SIGNED_IN)
        if (cloudSync == null) return AccountResult.Error(AccountError.SERVER_NOT_CONFIGURED)

        _syncState.value = _syncState.value.copy(status = SyncStatus.SYNCING, message = null)
        return try {
            cloudSync.uploadAll(uid)
            cloudSync.downloadAndMerge(uid)
            val now = System.currentTimeMillis()
            _syncState.value = SyncState(status = SyncStatus.SUCCESS, lastSyncedAt = now)
            AccountResult.Success(_currentUser.value!!)
        } catch (_: Exception) {
            _syncState.value = _syncState.value.copy(status = SyncStatus.ERROR, message = "sync_failed")
            AccountResult.Error(AccountError.SYNC_FAILED)
        }
    }

    private suspend fun persistAuth(token: String, user: User) {
        ServerSession.token = token
        settingsRepository.saveServerAuth(token, user.uid, user.email)
        _currentUser.value = user.copy(provider = AuthProvider.LOCAL)
    }

    private suspend fun syncAfterSignIn(uid: String) {
        if (cloudSync == null) return
        _syncState.value = _syncState.value.copy(status = SyncStatus.SYNCING, message = null)
        try {
            cloudSync.uploadAll(uid)
            cloudSync.downloadAndMerge(uid)
            _syncState.value = SyncState(
                status = SyncStatus.SUCCESS,
                lastSyncedAt = System.currentTimeMillis()
            )
        } catch (_: Exception) {
            _syncState.value = _syncState.value.copy(status = SyncStatus.ERROR, message = "sync_failed")
        }
    }
}
