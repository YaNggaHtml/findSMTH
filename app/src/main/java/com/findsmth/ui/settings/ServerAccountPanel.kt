package com.findsmth.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.data.repository.AccountError
import com.findsmth.data.repository.AccountResult
import com.findsmth.data.repository.SyncStatus
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.viewmodel.AccountViewModel
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun ServerAccountPanel(
    accountViewModel: AccountViewModel,
    onMessage: (String) -> Unit,
    accountErrorMessage: (AccountError) -> String
) {
    val serverUser by accountViewModel.currentUser.collectAsState()
    val syncState by accountViewModel.syncState.collectAsState()
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }
    var showRegister by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = CosmicColors.StarWhite,
        unfocusedTextColor = CosmicColors.StarWhite,
        focusedBorderColor = CosmicColors.MoonSilver,
        unfocusedBorderColor = CosmicColors.Border,
        cursorColor = CosmicColors.MoonSilver
    )

    val registerOk = stringResource(R.string.server_register_ok)
    val loginOk = stringResource(R.string.server_login_ok)
    val syncOk = stringResource(R.string.google_sync_ok)

    SettingsSection {
        Icon(
            imageVector = Icons.Outlined.Cloud,
            contentDescription = null,
            tint = CosmicColors.MoonSilver,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.server_account_title),
            color = CosmicColors.StarWhite,
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.server_account_body),
            color = CosmicColors.StarDim,
            style = MaterialTheme.typography.bodySmall
        )

        if (serverUser != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = serverUser!!.displayName, color = CosmicColors.StarWhite)
            Text(
                text = "@${serverUser!!.email.substringBefore("@")}",
                color = CosmicColors.StarDim,
                style = MaterialTheme.typography.bodySmall
            )
            syncState.lastSyncedAt?.let { syncedAt ->
                Spacer(modifier = Modifier.height(6.dp))
                val formatted = DateFormat.getDateTimeInstance().format(Date(syncedAt))
                Text(
                    text = stringResource(R.string.google_last_sync, formatted),
                    color = CosmicColors.MoonSilver,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        accountViewModel.syncNow { result ->
                            when (result) {
                                is AccountResult.Success -> onMessage(syncOk)
                                is AccountResult.Error -> onMessage(accountErrorMessage(result.code))
                            }
                        }
                    },
                    enabled = syncState.status != SyncStatus.SYNCING,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CosmicColors.MoonSilver)
                ) {
                    if (syncState.status == SyncStatus.SYNCING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = CosmicColors.MoonSilver,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.google_sync_now), color = CosmicColors.MoonSilver)
                    }
                }
                OutlinedButton(
                    onClick = { accountViewModel.signOut() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CosmicColors.MoonSilver)
                ) {
                    Text(stringResource(R.string.google_sign_out), color = CosmicColors.MoonSilver)
                }
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.auth_email_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.auth_password_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp)
            )
            if (showRegister) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text(stringResource(R.string.auth_display_name_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text(stringResource(R.string.server_handle)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    busy = true
                    scope.launch {
                        val result = if (showRegister) {
                            accountViewModel.registerWithEmail(email, password, displayName, handle)
                        } else {
                            accountViewModel.signInWithEmail(email, password)
                        }
                        busy = false
                        when (result) {
                            is AccountResult.Success -> onMessage(
                                if (showRegister) registerOk else loginOk
                            )
                            is AccountResult.Error -> onMessage(accountErrorMessage(result.code))
                        }
                    }
                },
                enabled = !busy && email.isNotBlank() && password.length >= 6 &&
                    (!showRegister || displayName.length >= 2),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CosmicColors.StarWhite,
                    contentColor = CosmicColors.SpaceBlack
                )
            ) {
                Text(
                    if (showRegister) stringResource(R.string.register_action)
                    else stringResource(R.string.login_action)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showRegister = !showRegister },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CosmicColors.MoonSilver)
            ) {
                Text(
                    if (showRegister) stringResource(R.string.server_have_account)
                    else stringResource(R.string.server_create_account),
                    color = CosmicColors.MoonSilver
                )
            }
        }
    }
}
