package com.findsmth.ui.craft

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.data.repository.CraftError
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import com.findsmth.ui.card.CollectibleCardView
import com.findsmth.ui.card.rarityLabel
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.viewmodel.CraftViewModel

@Composable
fun CraftTab(
    craftViewModel: CraftViewModel,
    onCrafted: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by craftViewModel.uiState.collectAsState()
    val cards by craftViewModel.playerCards.collectAsState()

    val filtered = cards.filter { card ->
        uiState.filterRarity?.let { card.rarity == it } ?: true
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = stringResource(R.string.craft_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CosmicColors.StarDim,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        RarityFilterRow(
            selected = uiState.filterRarity,
            onSelect = craftViewModel::setRarityFilter
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.craft_select_count, uiState.selectedCardIds.size, 3),
            style = MaterialTheme.typography.labelLarge,
            color = CosmicColors.StarWhite,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.craft_empty),
                    color = CosmicColors.StarDim,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { card ->
                    val selected = card.id in uiState.selectedCardIds
                    val canSelect = com.findsmth.domain.craft.CraftEngine.nextRarity(card.rarity) != null
                    Box {
                        CollectibleCardView(
                            card = card,
                            compact = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = canSelect && !uiState.isCrafting) {
                                    craftViewModel.toggleCard(card)
                                }
                                .graphicsLayer {
                                    alpha = when {
                                        !canSelect -> 0.4f
                                        selected -> 1f
                                        else -> 0.8f
                                    }
                                },
                            animated = false
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = CosmicColors.StarWhite,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        uiState.error?.let { error ->
            Text(
                text = craftErrorText(error),
                color = CosmicColors.MoonSilver,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        uiState.lastResult?.let { result ->
            Text(
                text = stringResource(
                    R.string.craft_success_hint,
                    result.templateOwner,
                    rarityLabel(result.toRarity)
                ),
                color = CosmicColors.MoonSilver,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = { craftViewModel.craft(onCrafted) },
            enabled = uiState.selectedCardIds.size == 3 && !uiState.isCrafting,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CosmicColors.StarWhite,
                contentColor = CosmicColors.SpaceBlack
            )
        ) {
            if (uiState.isCrafting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = CosmicColors.SpaceBlack,
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.craft_action).uppercase())
            }
        }
    }
}

@Composable
private fun RarityFilterRow(
    selected: Rarity?,
    onSelect: (Rarity?) -> Unit
) {
    val rarities = Rarity.entries.filter { it != Rarity.LEGENDARY }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text(stringResource(R.string.craft_filter_all)) },
            colors = filterChipColors()
        )
        rarities.forEach { rarity ->
            FilterChip(
                selected = selected == rarity,
                onClick = { onSelect(rarity) },
                label = { Text(rarityLabel(rarity)) },
                colors = filterChipColors()
            )
        }
    }
}

@Composable
private fun filterChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = CosmicColors.StarWhite,
    selectedLabelColor = CosmicColors.SpaceBlack,
    containerColor = CosmicColors.Surface,
    labelColor = CosmicColors.MoonSilver
)

@Composable
private fun craftErrorText(error: CraftError): String = when (error) {
    CraftError.InvalidSelection -> stringResource(R.string.craft_error_selection)
    CraftError.MaxRarity -> stringResource(R.string.craft_error_max_rarity)
    CraftError.CardsNotFound -> stringResource(R.string.craft_error_not_found)
    CraftError.Failed -> stringResource(R.string.craft_error_failed)
}

@Composable
fun CraftLobbyHint(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.AutoFixHigh,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = CosmicColors.MoonSilver.copy(alpha = 0.7f)
        )
        Text(
            text = stringResource(R.string.craft_title),
            style = MaterialTheme.typography.headlineSmall,
            color = CosmicColors.StarWhite,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
