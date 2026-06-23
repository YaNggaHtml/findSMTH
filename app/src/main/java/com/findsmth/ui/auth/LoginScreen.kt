package com.findsmth.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.data.repository.AuthError
import com.findsmth.data.repository.AuthResult
import com.findsmth.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onRegisterClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val invalidEmail = stringResource(R.string.auth_error_invalid_email)
    val invalidCredentials = stringResource(R.string.auth_error_invalid_credentials)
    val noAccount = stringResource(R.string.auth_error_no_account)
    val genericError = stringResource(R.string.auth_error_generic)

    fun authErrorMessage(code: AuthError): String = when (code) {
        AuthError.INVALID_EMAIL -> invalidEmail
        AuthError.INVALID_CREDENTIALS -> invalidCredentials
        AuthError.NO_ACCOUNT -> noAccount
        else -> genericError
    }

    AuthFormScaffold(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
        errorMessage = errorMessage,
        content = {
            AuthTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.auth_email_label)
            )
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.auth_password_label),
                isPassword = true
            )
        },
        primaryAction = {
            AuthPrimaryButton(
                text = stringResource(R.string.login_action),
                enabled = email.isNotBlank() && password.isNotBlank(),
                isLoading = isLoading,
                onClick = {
                    isLoading = true
                    errorMessage = null
                    authViewModel.login(email, password) { result ->
                        isLoading = false
                        when (result) {
                            is AuthResult.Success -> errorMessage = null
                            is AuthResult.Error -> errorMessage = authErrorMessage(result.code)
                        }
                    }
                }
            )
        },
        secondaryAction = {
            AuthLinkButton(
                text = stringResource(R.string.login_to_register),
                onClick = onRegisterClick
            )
        }
    )
}
