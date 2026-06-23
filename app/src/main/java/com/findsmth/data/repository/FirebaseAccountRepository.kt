package com.findsmth.data.repository

import android.app.Activity
import com.findsmth.BuildConfig
import com.findsmth.data.auth.GoogleSignInHelper
import com.findsmth.data.auth.GoogleSignInOutcome
import com.findsmth.data.sync.CollectionSync
import com.findsmth.domain.model.AuthProvider
import com.findsmth.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

class FirebaseAccountRepository(
    private val googleSignInHelper: GoogleSignInHelper,
    private val cloudSync: CollectionSync?
) : AccountRepository {

    private val auth: FirebaseAuth? =
        if (BuildConfig.FIREBASE_ENABLED) FirebaseAuth.getInstance() else null

    private val _syncState = MutableStateFlow(SyncState())
    override val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    override val currentUser: Flow<User?> = callbackFlow {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { firebase ->
            trySend(firebase.currentUser?.toUser())
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override fun currentUid(): String? = auth?.currentUser?.uid

    override suspend fun signInWithGoogle(activity: Activity): AccountResult {
        if (!BuildConfig.FIREBASE_ENABLED || auth == null || cloudSync == null) {
            return AccountResult.Error(AccountError.FIREBASE_NOT_CONFIGURED)
        }

        return when (val outcome = googleSignInHelper.signIn(activity)) {
            GoogleSignInOutcome.Cancelled ->
                AccountResult.Error(AccountError.SIGN_IN_CANCELLED)
            GoogleSignInOutcome.Failed ->
                AccountResult.Error(AccountError.GOOGLE_SIGN_IN_FAILED)
            GoogleSignInOutcome.WebClientIdMissing ->
                AccountResult.Error(AccountError.GOOGLE_WEB_CLIENT_ID_MISSING)
            is GoogleSignInOutcome.Success -> {
                val idToken = outcome.credential.idToken
                if (idToken.isNullOrBlank()) {
                    return AccountResult.Error(AccountError.GOOGLE_SIGN_IN_FAILED)
                }
                try {
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    val result = auth.signInWithCredential(credential).await()
                    val user = result.user?.toUser()
                        ?: return AccountResult.Error(AccountError.GOOGLE_SIGN_IN_FAILED)
                    syncAfterSignIn(user.uid)
                    AccountResult.Success(user)
                } catch (_: Exception) {
                    AccountResult.Error(AccountError.GOOGLE_SIGN_IN_FAILED)
                }
            }
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): AccountResult =
        AccountResult.Error(AccountError.SERVER_NOT_CONFIGURED)

    override suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        handle: String
    ): AccountResult = AccountResult.Error(AccountError.SERVER_NOT_CONFIGURED)

    override suspend fun signOut() {
        auth?.signOut()
        _syncState.value = SyncState()
    }

    override suspend fun syncCollectionNow(): AccountResult {
        val uid = currentUid()
            ?: return AccountResult.Error(AccountError.NOT_SIGNED_IN)
        if (cloudSync == null) {
            return AccountResult.Error(AccountError.FIREBASE_NOT_CONFIGURED)
        }

        _syncState.value = _syncState.value.copy(status = SyncStatus.SYNCING, message = null)
        return try {
            cloudSync.uploadAll(uid)
            cloudSync.downloadAndMerge(uid)
            val now = System.currentTimeMillis()
            _syncState.value = SyncState(status = SyncStatus.SUCCESS, lastSyncedAt = now)
            AccountResult.Success(auth!!.currentUser!!.toUser())
        } catch (_: Exception) {
            _syncState.value = _syncState.value.copy(
                status = SyncStatus.ERROR,
                message = "sync_failed"
            )
            AccountResult.Error(AccountError.SYNC_FAILED)
        }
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
            _syncState.value = _syncState.value.copy(
                status = SyncStatus.ERROR,
                message = "sync_failed"
            )
        }
    }

    private fun com.google.firebase.auth.FirebaseUser.toUser() = User(
        uid = uid,
        email = email.orEmpty(),
        displayName = displayName?.takeIf { it.isNotBlank() } ?: email.orEmpty(),
        photoUrl = photoUrl?.toString().orEmpty(),
        provider = AuthProvider.GOOGLE
    )
}
