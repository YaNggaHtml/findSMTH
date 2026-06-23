package com.findsmth.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.FeedDiscovery
import com.findsmth.ui.craft.CraftTab
import com.findsmth.ui.duel.DuelTab
import com.findsmth.ui.feed.FeedScreen
import com.findsmth.ui.home.CollectionTab
import com.findsmth.ui.navigation.tabTransition
import com.findsmth.ui.quest.QuestTab
import com.findsmth.ui.trade.TradeTab
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.CosmicFab
import com.findsmth.ui.theme.CosmicIconButton
import com.findsmth.ui.theme.CosmicScaffold
import com.findsmth.ui.viewmodel.CraftViewModel
import com.findsmth.ui.viewmodel.DuelViewModel
import com.findsmth.ui.viewmodel.QuestViewModel
import com.findsmth.ui.viewmodel.TradeViewModel

enum class MainTab {
    COLLECTION,
    QUESTS,
    FEED,
    TRADE,
    CRAFT,
    DUEL
}

@Composable
fun MainScreen(
    cards: List<CollectibleCard>,
    feedDiscoveries: List<FeedDiscovery>,
    questViewModel: QuestViewModel,
    duelViewModel: DuelViewModel,
    craftViewModel: CraftViewModel,
    tradeViewModel: TradeViewModel,
    onCameraClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onCardClick: (Long) -> Unit,
    onFeedDiscoveryClick: (String) -> Unit,
    onCrafted: (Long) -> Unit,
    onTraded: (Long) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.COLLECTION) }

    val title = when (selectedTab) {
        MainTab.COLLECTION -> stringResource(R.string.collection_title)
        MainTab.QUESTS -> stringResource(R.string.quests_title)
        MainTab.FEED -> stringResource(R.string.feed_title)
        MainTab.TRADE -> stringResource(R.string.trade_title)
        MainTab.CRAFT -> stringResource(R.string.craft_title)
        MainTab.DUEL -> stringResource(R.string.duel_title)
    }

    CosmicScaffold(
        title = title,
        actions = {
            CosmicIconButton(
                onClick = onSettingsClick,
                icon = Icons.Default.Settings,
                contentDescription = stringResource(R.string.settings)
            )
        },
        floatingActionButton = {
            if (selectedTab == MainTab.COLLECTION) {
                CosmicFab(
                    onClick = onCameraClick,
                    icon = Icons.Default.CameraAlt,
                    contentDescription = stringResource(R.string.camera_title)
                )
            }
        },
        bottomBar = {
            CosmicBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { padding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                tabTransition(targetState.ordinal > initialState.ordinal)
            },
            label = "main_tab"
        ) { tab ->
            when (tab) {
                MainTab.COLLECTION -> CollectionTab(
                    cards = cards,
                    onCardClick = onCardClick,
                    modifier = Modifier.padding(padding)
                )
                MainTab.QUESTS -> QuestTab(
                    questViewModel = questViewModel,
                    modifier = Modifier.padding(padding)
                )
                MainTab.FEED -> FeedScreen(
                    discoveries = feedDiscoveries,
                    onDiscoveryClick = onFeedDiscoveryClick,
                    modifier = Modifier.padding(padding)
                )
                MainTab.TRADE -> TradeTab(
                    tradeViewModel = tradeViewModel,
                    onTraded = onTraded,
                    modifier = Modifier.padding(padding)
                )
                MainTab.CRAFT -> CraftTab(
                    craftViewModel = craftViewModel,
                    onCrafted = onCrafted,
                    modifier = Modifier.padding(padding)
                )
                MainTab.DUEL -> DuelTab(
                    duelViewModel = duelViewModel,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
private fun CosmicBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    Column {
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 0.5.dp,
            color = CosmicColors.Divider.copy(alpha = 0.6f)
        )
        NavigationBar(
            containerColor = CosmicColors.Surface.copy(alpha = 0.97f),
            contentColor = CosmicColors.TextPrimary,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = selectedTab == MainTab.COLLECTION,
                onClick = { onTabSelected(MainTab.COLLECTION) },
                icon = { Icon(Icons.Default.Collections, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_collection)) },
                colors = navigationBarItemColors()
            )
        NavigationBarItem(
            selected = selectedTab == MainTab.QUESTS,
            onClick = { onTabSelected(MainTab.QUESTS) },
            icon = { Icon(Icons.Outlined.Flag, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_quests)) },
            colors = navigationBarItemColors()
        )
        NavigationBarItem(
            selected = selectedTab == MainTab.FEED,
                onClick = { onTabSelected(MainTab.FEED) },
                icon = { Icon(Icons.Default.Public, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_feed)) },
                colors = navigationBarItemColors()
            )
            NavigationBarItem(
                selected = selectedTab == MainTab.TRADE,
                onClick = { onTabSelected(MainTab.TRADE) },
                icon = { Icon(Icons.Outlined.SwapHoriz, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_trade)) },
                colors = navigationBarItemColors()
            )
            NavigationBarItem(
                selected = selectedTab == MainTab.CRAFT,
                onClick = { onTabSelected(MainTab.CRAFT) },
                icon = { Icon(Icons.Outlined.AutoFixHigh, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_craft)) },
                colors = navigationBarItemColors()
            )
            NavigationBarItem(
                selected = selectedTab == MainTab.DUEL,
                onClick = { onTabSelected(MainTab.DUEL) },
                icon = { Icon(Icons.Outlined.Shield, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_duel)) },
                colors = navigationBarItemColors()
            )
        }
    }
}

@Composable
private fun navigationBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = CosmicColors.TextPrimary,
    selectedTextColor = CosmicColors.TextPrimary,
    unselectedIconColor = CosmicColors.TextMuted,
    unselectedTextColor = CosmicColors.TextMuted,
    indicatorColor = CosmicColors.SurfaceOverlay
)
