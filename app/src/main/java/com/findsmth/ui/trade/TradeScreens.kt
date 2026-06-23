package com.findsmth.ui.trade

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.data.repository.TradeError
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.TradeOffer
import com.findsmth.domain.model.TradePhase
import com.findsmth.ui.card.CollectibleCardView
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.viewmodel.TradeViewModel

@Composable
fun TradeTab(
    tradeViewModel: TradeViewModel,
    onTraded: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by tradeViewModel.uiState.collectAsState()
    val playerCards by tradeViewModel.playerCards.collectAsState()

    when (uiState.phase) {
        TradePhase.BROWSE -> TradeBrowseScreen(
            offers = uiState.offers,
            isLoading = uiState.isLoadingOffers,
            onOfferClick = tradeViewModel::selectOffer,
            modifier = modifier
        )
        TradePhase.SELECT -> TradeSelectScreen(
            offer = uiState.selectedOffer,
            playerCards = playerCards,
            selectedCardId = uiState.selectedCardId,
            isTrading = uiState.isTrading,
            error = uiState.error,
            onSelectCard = tradeViewModel::selectPlayerCard,
            onConfirm = { tradeViewModel.confirmTrade(onTraded) },
            onBack = tradeViewModel::backToBrowse,
            modifier = modifier
        )
        TradePhase.SUCCESS -> TradeSuccessScreen(
            partnerName = uiState.lastResult?.partnerName.orEmpty(),
            onDone = tradeViewModel::resetAfterSuccess,
            modifier = modifier
        )
    }
}

@Composable
private fun TradeBrowseScreen(
    offers: List<TradeOffer>,
    isLoading: Boolean,
    onOfferClick: (TradeOffer) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = stringResource(R.string.trade_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CosmicColors.StarDim,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CosmicColors.StarWhite)
            }
        } else if (offers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.trade_empty),
                    color = CosmicColors.StarDim,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(offers, key = { it.id }) { offer ->
                    TradeOfferItem(offer = offer, onClick = { onOfferClick(offer) })
                }
            }
        }
    }
}

@Composable
private fun TradeOfferItem(
    offer: TradeOffer,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(CosmicColors.Nebula),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = offer.userName.firstOrNull()?.uppercaseChar()?.toString().orEmpty(),
                color = CosmicColors.StarWhite,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = offer.userName,
                color = CosmicColors.StarWhite,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.trade_offers, "@${offer.userHandle}"),
                color = CosmicColors.StarDim,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = offer.offeredCard.name,
                color = CosmicColors.MoonSilver,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Outlined.SwapHoriz,
                contentDescription = null,
                tint = CosmicColors.StarWhite,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TradeSelectScreen(
    offer: TradeOffer?,
    playerCards: List<CollectibleCard>,
    selectedCardId: Long?,
    isTrading: Boolean,
    error: TradeError?,
    onSelectCard: (Long) -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (offer == null) return

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack, enabled = !isTrading) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.trade_with, offer.userName),
                style = MaterialTheme.typography.titleMedium,
                color = CosmicColors.StarWhite
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.trade_they_offer),
            color = CosmicColors.StarDim,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(6.dp))
        CollectibleCardView(
            card = offer.offeredCard,
            compact = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.trade_you_give),
            color = CosmicColors.StarDim,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (playerCards.isEmpty()) {
            Text(
                text = stringResource(R.string.trade_no_cards),
                color = CosmicColors.MoonSilver,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(playerCards, key = { it.id }) { card ->
                    val selected = card.id == selectedCardId
                    Box {
                        CollectibleCardView(
                            card = card,
                            compact = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isTrading) { onSelectCard(card.id) }
                                .graphicsLayer { alpha = if (selected) 1f else 0.8f }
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

        error?.let {
            Text(
                text = tradeErrorText(it),
                color = CosmicColors.MoonSilver,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = onConfirm,
            enabled = selectedCardId != null && !isTrading && playerCards.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CosmicColors.StarWhite,
                contentColor = CosmicColors.SpaceBlack
            )
        ) {
            if (isTrading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = CosmicColors.SpaceBlack,
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.trade_confirm).uppercase())
            }
        }
    }
}

@Composable
private fun TradeSuccessScreen(
    partnerName: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.SwapHoriz,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = CosmicColors.MoonSilver
        )
        Text(
            text = stringResource(R.string.trade_success, partnerName),
            style = MaterialTheme.typography.titleLarge,
            color = CosmicColors.StarWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onDone,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CosmicColors.StarWhite,
                contentColor = CosmicColors.SpaceBlack
            )
        ) {
            Text(stringResource(R.string.trade_back).uppercase())
        }
    }
}

@Composable
private fun tradeErrorText(error: TradeError): String = when (error) {
    TradeError.NoOffer -> stringResource(R.string.trade_error_offer)
    TradeError.CardNotFound -> stringResource(R.string.trade_error_card)
    TradeError.SameCard -> stringResource(R.string.trade_error_same)
    TradeError.Failed -> stringResource(R.string.trade_error_failed)
}
