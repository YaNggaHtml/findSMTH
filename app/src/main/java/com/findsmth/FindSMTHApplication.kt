package com.findsmth

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.findsmth.BuildConfig
import com.findsmth.data.ai.NanoAiService
import com.findsmth.data.ai.OnDeviceAiService
import com.findsmth.data.auth.GoogleSignInHelper
import com.findsmth.data.remote.FindSMTHApiClient
import com.findsmth.data.remote.GeminiService
import com.findsmth.data.remote.ServerSession
import com.findsmth.data.local.AppDatabase
import com.findsmth.data.repository.AccountRepository
import com.findsmth.data.repository.ApiAccountRepository
import com.findsmth.data.repository.ApiFeedRepository
import com.findsmth.data.repository.CardRepository
import com.findsmth.data.repository.DemoFeedRepository
import com.findsmth.data.repository.FirebaseAccountRepository
import com.findsmth.data.repository.NoOpAccountRepository
import com.findsmth.data.repository.SettingsRepository
import com.findsmth.data.sync.ApiCloudSync
import com.findsmth.data.sync.CollectionCloudSync
import com.findsmth.data.sync.CollectionSync
import com.findsmth.util.ImageLabeler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FindSMTHApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    val database by lazy { AppDatabase.getInstance(this) }
    val settingsRepository by lazy { SettingsRepository(this) }

    val apiClient by lazy {
        if (!BuildConfig.API_ENABLED) null
        else FindSMTHApiClient(BuildConfig.API_BASE_URL) { ServerSession.token }
    }

    val cloudSync: CollectionSync? by lazy {
        when {
            apiClient != null -> ApiCloudSync(database.cardDao(), apiClient!!) { ServerSession.token }
            BuildConfig.FIREBASE_ENABLED -> CollectionCloudSync(database.cardDao())
            else -> null
        }
    }

    val cardRepository by lazy {
        CardRepository(
            cardDao = database.cardDao(),
            cloudSync = cloudSync,
            serverUidProvider = if (BuildConfig.API_ENABLED) {
                { accountRepository.currentUid() }
            } else {
                null
            }
        )
    }

    val geminiService by lazy { GeminiService() }
    val nanoAiService by lazy { NanoAiService() }
    val onDeviceAiService by lazy { OnDeviceAiService(geminiService, nanoAiService) }

    private val demoFeedRepository by lazy { com.findsmth.data.repository.DemoFeedRepository() }

    val feedRepository by lazy {
        val client = apiClient
        if (client != null) ApiFeedRepository(client, demoFeedRepository)
        else demoFeedRepository
    }

    val duelRepository by lazy {
        com.findsmth.data.repository.DuelRepository(feedRepository, apiClient)
    }
    val craftRepository by lazy {
        com.findsmth.data.repository.CraftRepository(cardRepository, feedRepository)
    }
    val tradeRepository by lazy {
        com.findsmth.data.repository.TradeRepository(cardRepository, feedRepository)
    }
    val questRepository by lazy {
        com.findsmth.data.repository.QuestRepository(database.questDao())
    }
    val authRepository by lazy { com.findsmth.data.repository.LocalAuthRepository(this) }
    val googleSignInHelper by lazy { GoogleSignInHelper(this) }

    val accountRepository: AccountRepository by lazy {
        when {
            apiClient != null && cloudSync != null -> ApiAccountRepository(
                apiClient = apiClient!!,
                settingsRepository = settingsRepository,
                cloudSync = cloudSync
            )
            BuildConfig.FIREBASE_ENABLED && cloudSync is CollectionCloudSync -> {
                FirebaseAccountRepository(googleSignInHelper, cloudSync)
            }
            else -> NoOpAccountRepository()
        }
    }

    override fun onCreate() {
        super.onCreate()
        ImageLabeler.init(this)
        appScope.launch(Dispatchers.IO) {
            try {
                val language = settingsRepository.language.first()
                val locale = if (language == "en") "en" else "ru"
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(locale))
                questRepository.ensureInitialized()
                ServerSession.token = settingsRepository.serverToken.first().ifBlank { null }
                nanoAiService.warmup()
            } catch (_: Exception) {
                // Do not crash app startup if settings init fails
            }
        }
    }
}
