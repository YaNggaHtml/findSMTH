package com.findsmth.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.findsmth.data.repository.AccountError
import com.findsmth.data.repository.AccountRepository
import com.findsmth.data.repository.AccountResult
import com.findsmth.domain.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel(
    private val accountRepository: AccountRepository
) : ViewModel() {

    val currentUser = accountRepository.currentUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val syncState = accountRepository.syncState

    fun signInWithGoogle(activity: Activity, onResult: (AccountResult) -> Unit) {
        viewModelScope.launch {
            onResult(accountRepository.signInWithGoogle(activity))
        }
    }

    fun signOut() {
        viewModelScope.launch {
            accountRepository.signOut()
        }
    }

    fun syncNow(onResult: (AccountResult) -> Unit) {
        viewModelScope.launch {
            onResult(accountRepository.syncCollectionNow())
        }
    }

    suspend fun signInWithEmail(email: String, password: String): AccountResult =
        accountRepository.signInWithEmail(email, password)

    suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        handle: String
    ): AccountResult = accountRepository.registerWithEmail(email, password, displayName, handle)
}

class AccountViewModelFactory(
    private val accountRepository: AccountRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AccountViewModel::class.java)) {
            return AccountViewModel(accountRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
