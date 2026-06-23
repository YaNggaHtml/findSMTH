package com.findsmth.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.findsmth.data.repository.AuthError
import com.findsmth.data.repository.AuthRepository
import com.findsmth.data.repository.AuthResult
import com.findsmth.domain.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun login(email: String, password: String, onResult: (AuthResult) -> Unit) {
        viewModelScope.launch {
            onResult(authRepository.login(email, password))
        }
    }

    fun register(
        displayName: String,
        email: String,
        password: String,
        confirmPassword: String,
        onResult: (AuthResult) -> Unit
    ) {
        viewModelScope.launch {
            if (password != confirmPassword) {
                onResult(AuthResult.Error(AuthError.PASSWORDS_MISMATCH))
                return@launch
            }
            onResult(authRepository.register(displayName, email, password))
        }
    }

    fun logout(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}

class AuthViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(authRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
