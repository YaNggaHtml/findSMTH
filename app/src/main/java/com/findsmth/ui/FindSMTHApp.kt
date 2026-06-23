package com.findsmth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.findsmth.FindSMTHApplication
import com.findsmth.R
import com.findsmth.config.AuthConfig
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.FeedDiscovery
import com.findsmth.domain.model.User
import com.findsmth.ui.auth.AuthNavHost
import com.findsmth.ui.camera.CameraScreen
import com.findsmth.ui.card.CardDetailScreen
import com.findsmth.ui.card.CardRevealScreen
import com.findsmth.ui.feed.FeedDetailScreen
import com.findsmth.ui.main.MainScreen
import com.findsmth.ui.loading.LoadingScreen
import com.findsmth.ui.navigation.Routes
import com.findsmth.ui.navigation.popEnter
import com.findsmth.ui.navigation.popExit
import com.findsmth.ui.navigation.pushEnter
import com.findsmth.ui.navigation.pushExit
import com.findsmth.ui.settings.SettingsScreen
import com.findsmth.ui.viewmodel.AccountViewModel
import com.findsmth.ui.viewmodel.AccountViewModelFactory
import com.findsmth.ui.viewmodel.AuthViewModel
import com.findsmth.ui.viewmodel.AuthViewModelFactory
import com.findsmth.ui.viewmodel.CardGenerationViewModel
import com.findsmth.ui.viewmodel.CardGenerationViewModelFactory
import com.findsmth.ui.viewmodel.CraftViewModel
import com.findsmth.ui.viewmodel.CraftViewModelFactory
import com.findsmth.ui.viewmodel.DuelViewModel
import com.findsmth.ui.viewmodel.DuelViewModelFactory
import com.findsmth.ui.viewmodel.FeedViewModel
import com.findsmth.ui.viewmodel.FeedViewModelFactory
import com.findsmth.ui.viewmodel.HomeViewModel
import com.findsmth.ui.viewmodel.HomeViewModelFactory
import com.findsmth.ui.viewmodel.QuestViewModel
import com.findsmth.ui.viewmodel.QuestViewModelFactory
import com.findsmth.ui.viewmodel.TradeViewModel
import com.findsmth.ui.viewmodel.TradeViewModelFactory
import java.net.URLDecoder

@Composable
fun FindSMTHApp() {
    val context = LocalContext.current
    val app = context.applicationContext as FindSMTHApplication

    if (AuthConfig.enabled) {
        val authViewModel: AuthViewModel = viewModel(
            factory = AuthViewModelFactory(app.authRepository)
        )
        val currentUser by authViewModel.currentUser.collectAsState()
        if (currentUser == null) {
            AuthNavHost(authViewModel = authViewModel)
            return
        }
        MainAppNavHost(app = app, currentUser = currentUser, authViewModel = authViewModel)
    } else {
        MainAppNavHost(app = app, currentUser = null, authViewModel = null)
    }
}

@Composable
private fun MainAppNavHost(
    app: FindSMTHApplication,
    currentUser: User?,
    authViewModel: AuthViewModel?
) {
    val navController = rememberNavController()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(app.cardRepository, app.settingsRepository)
    )
    val feedViewModel: FeedViewModel = viewModel(
        factory = FeedViewModelFactory(app.feedRepository)
    )
    val duelViewModel: DuelViewModel = viewModel(
        factory = DuelViewModelFactory(app.cardRepository, app.duelRepository, app.settingsRepository)
    )
    val craftViewModel: CraftViewModel = viewModel(
        factory = CraftViewModelFactory(
            app.cardRepository,
            app.craftRepository,
            app.settingsRepository
        )
    )
    val tradeViewModel: TradeViewModel = viewModel(
        factory = TradeViewModelFactory(
            app.cardRepository,
            app.tradeRepository,
            app.settingsRepository
        )
    )
    val questViewModel: QuestViewModel = viewModel(
        factory = QuestViewModelFactory(app.questRepository, app.settingsRepository)
    )
    val accountViewModel: AccountViewModel = viewModel(
        factory = AccountViewModelFactory(app.accountRepository)
    )
    val cards by homeViewModel.cards.collectAsState()
    val feedDiscoveries by feedViewModel.discoveries.collectAsState()
    val language by homeViewModel.language.collectAsState()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            MainScreen(
                cards = cards,
                feedDiscoveries = feedDiscoveries,
                questViewModel = questViewModel,
                duelViewModel = duelViewModel,
                craftViewModel = craftViewModel,
                tradeViewModel = tradeViewModel,
                onCameraClick = { navController.navigate(Routes.CAMERA) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onCardClick = { id -> navController.navigate(Routes.cardDetail(id)) },
                onFeedDiscoveryClick = { id -> navController.navigate(Routes.feedDetail(id)) },
                onCrafted = { cardId ->
                    navController.navigate(Routes.reveal(cardId))
                },
                onTraded = { cardId ->
                    navController.navigate(Routes.reveal(cardId))
                }
            )
        }

        composable(
            route = Routes.CAMERA,
            enterTransition = { pushEnter() },
            exitTransition = { pushExit() },
            popEnterTransition = { popEnter() },
            popExitTransition = { popExit() }
        ) {
            CameraScreen(
                onPhotoCaptured = { path ->
                    navController.navigate(Routes.loading(path)) {
                        popUpTo(Routes.CAMERA) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.LOADING,
            arguments = listOf(navArgument("photoPath") { type = NavType.StringType }),
            enterTransition = { pushEnter() },
            exitTransition = { pushExit() },
            popEnterTransition = { popEnter() },
            popExitTransition = { popExit() }
        ) { backStackEntry ->
            val encodedPath = backStackEntry.arguments?.getString("photoPath").orEmpty()
            val photoPath = URLDecoder.decode(encodedPath, Charsets.UTF_8.name())

            val generationViewModel: CardGenerationViewModel = viewModel(
                factory = CardGenerationViewModelFactory(
                    app.cardRepository,
                    app.settingsRepository,
                    app.questRepository,
                    app.onDeviceAiService
                )
            )

            LaunchedEffect(photoPath) {
                generationViewModel.generateCard(photoPath)
            }

            val state by generationViewModel.state.collectAsState()

            LaunchedEffect(state.savedCardId) {
                val cardId = state.savedCardId ?: return@LaunchedEffect
                navController.navigate(Routes.reveal(cardId)) {
                    popUpTo(Routes.HOME)
                }
            }

            val genericError = stringResource(R.string.error_generic)
            val timeoutError = stringResource(R.string.error_timeout)
            val duplicateError = stringResource(
                R.string.error_duplicate,
                state.duplicateCardName ?: "?"
            )

            when {
                state.isLoading -> LoadingScreen(statusMessage = state.statusMessage)
                state.error != null -> {
                    val message = when (state.error) {
                        "TIMEOUT" -> timeoutError
                        "DUPLICATE_CARD" -> duplicateError
                        "PHOTO_NOT_FOUND" -> stringResource(R.string.error_photo_not_found)
                        "INVALID_API_KEY" -> stringResource(R.string.error_invalid_key)
                        "NETWORK" -> stringResource(R.string.error_network)
                        "QUOTA_EXCEEDED" -> stringResource(R.string.error_quota)
                        "API_ERROR" -> stringResource(R.string.error_api_error)
                        "SCAN_EMPTY", "SCAN_WEAK" -> stringResource(R.string.error_scan_failed)
                        "API_KEY_REQUIRED" -> stringResource(R.string.error_api_key_required)
                        else -> genericError
                    }
                    ErrorScreen(
                        message = message,
                        onRetry = { generationViewModel.generateCard(photoPath) },
                        onBack = { navController.popBackStack(Routes.HOME, false) }
                    )
                }
                state.savedCardId != null -> LoadingScreen(statusMessage = "GENERATING")
            }
        }

        composable(
            route = Routes.REVEAL,
            arguments = listOf(navArgument("cardId") { type = NavType.LongType }),
            enterTransition = { pushEnter() },
            exitTransition = { pushExit() },
            popEnterTransition = { popEnter() },
            popExitTransition = { popExit() }
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getLong("cardId") ?: 0L
            var card by remember { mutableStateOf<CollectibleCard?>(null) }
            val questCompletion by app.questRepository.recentCompletion.collectAsState()

            LaunchedEffect(cardId) {
                card = app.cardRepository.getCardById(cardId)
            }

            card?.let {
                CardRevealScreen(
                    card = it,
                    questCompletedTitle = questCompletion?.title,
                    onAddToCollection = {
                        app.questRepository.consumeRecentCompletion()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(
            route = Routes.CARD_DETAIL,
            arguments = listOf(navArgument("cardId") { type = NavType.LongType }),
            enterTransition = { pushEnter() },
            exitTransition = { pushExit() },
            popEnterTransition = { popEnter() },
            popExitTransition = { popExit() }
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getLong("cardId") ?: 0L
            var card by remember { mutableStateOf<CollectibleCard?>(null) }

            LaunchedEffect(cardId) {
                card = app.cardRepository.getCardById(cardId)
            }

            card?.let {
                CardDetailScreen(
                    card = it,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Routes.SETTINGS,
            enterTransition = { pushEnter() },
            exitTransition = { pushExit() },
            popEnterTransition = { popEnter() },
            popExitTransition = { popExit() }
        ) {
            SettingsScreen(
                settingsRepository = app.settingsRepository,
                geminiService = app.geminiService,
                nanoAiService = app.nanoAiService,
                accountViewModel = accountViewModel,
                currentLanguage = language,
                currentUser = currentUser,
                onLogout = authViewModel?.let { vm -> { vm.logout() } },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FEED_DETAIL,
            arguments = listOf(navArgument("discoveryId") { type = NavType.StringType }),
            enterTransition = { pushEnter() },
            exitTransition = { pushExit() },
            popEnterTransition = { popEnter() },
            popExitTransition = { popExit() }
        ) { backStackEntry ->
            val discoveryId = backStackEntry.arguments?.getString("discoveryId").orEmpty()
            var discovery by remember { mutableStateOf<FeedDiscovery?>(null) }

            LaunchedEffect(discoveryId) {
                discovery = app.feedRepository.getDiscoveryById(discoveryId)
            }

            discovery?.let {
                FeedDetailScreen(
                    discovery = it,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun ErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            color = com.findsmth.ui.theme.CosmicColors.MoonSilver,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = com.findsmth.ui.theme.CosmicColors.StarWhite,
                contentColor = com.findsmth.ui.theme.CosmicColors.SpaceBlack
            )
        ) {
            Text(stringResource(R.string.retry).uppercase())
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onBack) {
            Text(
                stringResource(R.string.back).uppercase(),
                color = com.findsmth.ui.theme.CosmicColors.StarDim
            )
        }
    }
}
