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
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onLoginClick: () -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val invalidEmail = stringResource(R.string.auth_error_invalid_email)
    val passwordShort = stringResource(R.string.auth_error_password_short)
    val passwordMismatch = stringResource(R.string.auth_error_password_mismatch)
    val displayNameEmpty = stringResource(R.string.auth_error_display_name)
    val emailExists = stringResource(R.string.auth_error_email_exists)
    val genericError = stringResource(R.string.auth_error_generic)

    fun authErrorMessage(code: AuthError): String = when (code) {
        AuthError.INVALID_EMAIL -> invalidEmail
        AuthError.PASSWORD_TOO_SHORT -> passwordShort
        AuthError.PASSWORDS_MISMATCH -> passwordMismatch
        AuthError.DISPLAY_NAME_EMPTY -> displayNameEmpty
        AuthError.EMAIL_ALREADY_EXISTS -> emailExists
        else -> genericError
    }

    AuthFormScaffold(
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        errorMessage = errorMessage,
        content = {
            AuthTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = stringResource(R.string.auth_display_name_label)
            )
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = stringResource(R.string.auth_confirm_password_label),
                isPassword = true
            )
        },
        primaryAction = {
            AuthPrimaryButton(
                text = stringResource(R.string.register_action),
                enabled = displayName.isNotBlank() &&
                    email.isNotBlank() &&
                    password.isNotBlank() &&
                    confirmPassword.isNotBlank(),
                isLoading = isLoading,
                onClick = {
                    isLoading = true
                    errorMessage = null
                    authViewModel.register(displayName, email, password, confirmPassword) { result ->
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
                text = stringResource(R.string.register_to_login),
                onClick = onLoginClick
            )
        }
    )
}
