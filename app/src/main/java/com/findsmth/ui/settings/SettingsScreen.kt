package com.findsmth.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.findsmth.BuildConfig
import com.findsmth.R
import com.findsmth.data.ai.NanoAiService
import com.findsmth.data.remote.GeminiService
import com.findsmth.data.repository.AccountError
import com.findsmth.data.repository.AccountResult
import com.findsmth.data.repository.SettingsRepository
import com.findsmth.data.repository.SyncStatus
import com.findsmth.domain.model.AppThemeMode
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.CosmicIconButton
import com.findsmth.ui.theme.CosmicScaffold
import com.findsmth.ui.viewmodel.AccountViewModel
import com.findsmth.util.findActivity
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    geminiService: GeminiService,
    nanoAiService: NanoAiService,
    accountViewModel: AccountViewModel,
    currentLanguage: String,
    currentUser: com.findsmth.domain.model.User? = null,
    onLogout: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val googleUser by accountViewModel.currentUser.collectAsState()
    val syncState by accountViewModel.syncState.collectAsState()
    val savedApiKey by settingsRepository.apiKey.collectAsState(initial = "")
    val savedUseCloud by settingsRepository.useCloudAi.collectAsState(initial = false)
    val savedTheme by settingsRepository.appTheme.collectAsState(
        initial = AppThemeMode.DARK.storageKey
    )

    var isSigningIn by remember { mutableStateOf(false) }
    var selectedLanguage by remember(currentLanguage) { mutableStateOf(currentLanguage) }
    var selectedTheme by remember(savedTheme) {
        mutableStateOf(AppThemeMode.fromKey(savedTheme))
    }
    var apiKeyInput by remember { mutableStateOf("") }
    var useCloudEnabled by remember { mutableStateOf(false) }
    var isTestingAi by remember { mutableStateOf(false) }
    var showKeySuccess by remember { mutableStateOf(false) }
    var keyLoaded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var nanoStatus by remember { mutableStateOf(FeatureStatus.UNAVAILABLE) }
    var isDownloadingNano by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val savedMessage = stringResource(R.string.settings_saved)
    val apiKeySavedMessage = stringResource(R.string.api_key_saved)
    val aiTestOk = stringResource(R.string.ai_test_ok)
    val aiTestFail = stringResource(R.string.ai_test_fail)
    val signInOk = stringResource(R.string.google_sign_in_ok)
    val firebaseNotConfigured = stringResource(R.string.google_firebase_not_configured)
    val syncOk = stringResource(R.string.google_sync_ok)

    val webClientMissing = stringResource(R.string.google_web_client_missing)
    val signInFailed = stringResource(R.string.google_sign_in_failed)
    val signInCancelled = stringResource(R.string.google_sign_in_cancelled)
    val syncFailed = stringResource(R.string.google_sync_failed)
    val serverLoginFailed = stringResource(R.string.server_login_failed)
    val serverEmailTaken = stringResource(R.string.server_email_taken)
    val serverHandleTaken = stringResource(R.string.server_handle_taken)
    val serverRegisterFailed = stringResource(R.string.server_register_failed)
    val serverNotConfigured = stringResource(R.string.server_not_configured)

    fun accountErrorMessage(code: AccountError): String = when (code) {
        AccountError.FIREBASE_NOT_CONFIGURED -> firebaseNotConfigured
        AccountError.GOOGLE_WEB_CLIENT_ID_MISSING -> webClientMissing
        AccountError.GOOGLE_SIGN_IN_FAILED -> signInFailed
        AccountError.SIGN_IN_CANCELLED -> signInCancelled
        AccountError.SYNC_FAILED -> syncFailed
        AccountError.NOT_SIGNED_IN -> signInFailed
        AccountError.INVALID_CREDENTIALS -> serverLoginFailed
        AccountError.EMAIL_TAKEN -> serverEmailTaken
        AccountError.HANDLE_TAKEN -> serverHandleTaken
        AccountError.REGISTER_FAILED -> serverRegisterFailed
        AccountError.SERVER_NOT_CONFIGURED -> serverNotConfigured
    }

    LaunchedEffect(savedApiKey) {
        if (!keyLoaded) {
            apiKeyInput = savedApiKey
            keyLoaded = true
        }
    }

    LaunchedEffect(savedUseCloud) {
        useCloudEnabled = savedUseCloud
    }

    LaunchedEffect(Unit) {
        nanoStatus = nanoAiService.checkStatus()
    }

    LaunchedEffect(showKeySuccess) {
        if (showKeySuccess) {
            delay(3_500)
            showKeySuccess = false
        }
    }

    val nanoStatusText = when (nanoStatus) {
        FeatureStatus.AVAILABLE -> stringResource(R.string.settings_ai_nano_ready)
        FeatureStatus.DOWNLOADABLE -> stringResource(R.string.settings_ai_nano_downloadable)
        FeatureStatus.DOWNLOADING -> stringResource(R.string.settings_ai_nano_downloading)
        else -> stringResource(R.string.settings_ai_nano_optional)
    }

    CosmicScaffold(
        title = stringResource(R.string.settings_title),
        navigationIcon = {
            CosmicIconButton(
                onClick = onBack,
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .padding(bottom = 72.dp)
            ) {
                if (BuildConfig.API_ENABLED) {
                    ServerAccountPanel(
                        accountViewModel = accountViewModel,
                        onMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        accountErrorMessage = ::accountErrorMessage
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                SettingsSection {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = CosmicColors.MoonSilver,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.google_account_title),
                        color = CosmicColors.StarWhite,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.google_account_body),
                        color = CosmicColors.StarDim,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.google_photos_note),
                        color = CosmicColors.StarDim,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (googleUser != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = googleUser!!.displayName,
                            color = CosmicColors.StarWhite
                        )
                        Text(
                            text = googleUser!!.email,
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
                                        scope.launch {
                                            when (result) {
                                                is AccountResult.Success ->
                                                    snackbarHostState.showSnackbar(syncOk)
                                                is AccountResult.Error ->
                                                    snackbarHostState.showSnackbar(
                                                        accountErrorMessage(result.code)
                                                    )
                                            }
                                        }
                                    }
                                },
                                enabled = syncState.status != SyncStatus.SYNCING,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    CosmicColors.MoonSilver
                                )
                            ) {
                                if (syncState.status == SyncStatus.SYNCING) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = CosmicColors.MoonSilver,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        stringResource(R.string.google_sync_now),
                                        color = CosmicColors.MoonSilver
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { accountViewModel.signOut() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    CosmicColors.MoonSilver
                                )
                            ) {
                                Text(
                                    stringResource(R.string.google_sign_out),
                                    color = CosmicColors.MoonSilver
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val activity = context.findActivity() ?: return@Button
                                isSigningIn = true
                                accountViewModel.signInWithGoogle(activity) { result ->
                                    isSigningIn = false
                                    scope.launch {
                                        when (result) {
                                            is AccountResult.Success ->
                                                snackbarHostState.showSnackbar(signInOk)
                                            is AccountResult.Error ->
                                                snackbarHostState.showSnackbar(
                                                    accountErrorMessage(result.code)
                                                )
                                        }
                                    }
                                }
                            },
                            enabled = !isSigningIn && BuildConfig.FIREBASE_ENABLED,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CosmicColors.StarWhite,
                                contentColor = CosmicColors.SpaceBlack
                            )
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = CosmicColors.SpaceBlack,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(stringResource(R.string.google_sign_in))
                            }
                        }
                        if (!BuildConfig.FIREBASE_ENABLED) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = firebaseNotConfigured,
                                color = CosmicColors.StarDim,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (currentUser != null) {
                    SettingsSection {
                        Text(
                            text = stringResource(R.string.auth_account_title),
                            color = CosmicColors.StarWhite,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = currentUser.displayName, color = CosmicColors.StarWhite)
                        Text(
                            text = currentUser.email,
                            color = CosmicColors.StarDim,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onLogout?.invoke() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                CosmicColors.MoonSilver
                            )
                        ) {
                            Text(stringResource(R.string.logout), color = CosmicColors.MoonSilver)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                SettingsSection {
                    Icon(
                        imageVector = Icons.Outlined.Cloud,
                        contentDescription = null,
                        tint = CosmicColors.MoonSilver,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_cloud_ai_title),
                        color = CosmicColors.StarWhite,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.settings_cloud_ai_body),
                        color = CosmicColors.StarDim,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.settings_use_cloud_ai),
                            color = CosmicColors.MoonSilver,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = useCloudEnabled,
                            onCheckedChange = { checked ->
                                useCloudEnabled = checked
                                scope.launch { settingsRepository.setUseCloudAi(checked) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CosmicColors.StarWhite,
                                checkedTrackColor = CosmicColors.MoonSilver,
                                uncheckedThumbColor = CosmicColors.StarDim,
                                uncheckedTrackColor = CosmicColors.Border
                            )
                        )
                    }

                    AnimatedVisibility(
                        visible = useCloudEnabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            ApiKeySetupPanel(
                                apiKeyInput = apiKeyInput,
                                onApiKeyChange = { apiKeyInput = it },
                                hasSavedKey = savedApiKey.length >= 20,
                                isTesting = isTestingAi,
                                showSuccess = showKeySuccess,
                                onTest = {
                                    scope.launch {
                                        isTestingAi = true
                                        val result = geminiService.testConnection(apiKeyInput)
                                        snackbarHostState.showSnackbar(
                                            if (result.isSuccess) aiTestOk else aiTestFail
                                        )
                                        isTestingAi = false
                                    }
                                },
                                onSave = {
                                    scope.launch {
                                        settingsRepository.saveApiKey(apiKeyInput)
                                        apiKeyInput = settingsRepository.apiKey.first()
                                        showKeySuccess = true
                                        snackbarHostState.showSnackbar(apiKeySavedMessage)
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SettingsSection {
                    Icon(
                        imageVector = Icons.Outlined.Memory,
                        contentDescription = null,
                        tint = CosmicColors.MoonSilver,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_on_device_ai_title),
                        color = CosmicColors.StarWhite,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.settings_on_device_ai_body),
                        color = CosmicColors.StarDim,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = nanoStatusText,
                        color = CosmicColors.MoonSilver,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (nanoStatus == FeatureStatus.DOWNLOADABLE && !isDownloadingNano) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isDownloadingNano = true
                                    try {
                                        nanoAiService.downloadModel().collect { status ->
                                            when (status) {
                                                DownloadStatus.DownloadCompleted -> {
                                                    nanoStatus = FeatureStatus.AVAILABLE
                                                }
                                                is DownloadStatus.DownloadFailed -> {
                                                    nanoStatus = nanoAiService.checkStatus()
                                                }
                                                else -> Unit
                                            }
                                        }
                                    } finally {
                                        isDownloadingNano = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                CosmicColors.MoonSilver
                            )
                        ) {
                            Text(
                                stringResource(R.string.settings_ai_nano_install),
                                color = CosmicColors.MoonSilver
                            )
                        }
                    }

                    if (isDownloadingNano || nanoStatus == FeatureStatus.DOWNLOADING) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = CosmicColors.StarWhite,
                            trackColor = CosmicColors.Border
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    stringResource(R.string.theme_label),
                    color = CosmicColors.TextMuted,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(8.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTheme == AppThemeMode.DARK,
                        onClick = {
                            selectedTheme = AppThemeMode.DARK
                            scope.launch { settingsRepository.saveAppTheme(AppThemeMode.DARK) }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        colors = segmentedColors()
                    ) {
                        Text(stringResource(R.string.theme_dark))
                    }
                    SegmentedButton(
                        selected = selectedTheme == AppThemeMode.LIGHT,
                        onClick = {
                            selectedTheme = AppThemeMode.LIGHT
                            scope.launch { settingsRepository.saveAppTheme(AppThemeMode.LIGHT) }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        colors = segmentedColors()
                    ) {
                        Text(stringResource(R.string.theme_light))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    stringResource(R.string.language_label),
                    color = CosmicColors.StarDim,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(8.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedLanguage == "ru",
                        onClick = { selectedLanguage = "ru" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        colors = segmentedColors()
                    ) {
                        Text(stringResource(R.string.language_ru))
                    }
                    SegmentedButton(
                        selected = selectedLanguage == "en",
                        onClick = { selectedLanguage = "en" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        colors = segmentedColors()
                    ) {
                        Text(stringResource(R.string.language_en))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        scope.launch {
                            settingsRepository.saveLanguage(selectedLanguage)
                            val locale = if (selectedLanguage == "en") "en" else "ru"
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags(locale)
                            )
                            snackbarHostState.showSnackbar(savedMessage)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicColors.Accent,
                        contentColor = CosmicColors.Background
                    )
                ) {
                    Text(stringResource(R.string.save).uppercase())
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun segmentedColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = CosmicColors.Accent,
    activeContentColor = CosmicColors.Background,
    inactiveContainerColor = CosmicColors.Surface,
    inactiveContentColor = CosmicColors.TextSecondary
)
