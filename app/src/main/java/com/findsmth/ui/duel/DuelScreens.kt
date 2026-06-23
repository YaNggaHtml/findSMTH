package com.findsmth.ui.duel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findsmth.R
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.DuelMatchResult
import com.findsmth.domain.model.DuelPhase
import com.findsmth.domain.model.DuelRoundResult
import com.findsmth.domain.duel.DuelEngine
import com.findsmth.ui.card.CardSkillsSection
import com.findsmth.ui.card.CollectibleCardView
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.viewmodel.DuelUiState
import com.findsmth.ui.viewmodel.DuelViewModel

@Composable
fun DuelTab(
    duelViewModel: DuelViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by duelViewModel.uiState.collectAsState()
    val playerCards by duelViewModel.playerCards.collectAsState()

    when (uiState.phase) {
        DuelPhase.LOBBY -> DuelLobbyScreen(
            cardCount = playerCards.size,
            onStart = duelViewModel::startSelecting,
            modifier = modifier
        )
        DuelPhase.SELECTING -> DuelSelectScreen(
            cards = playerCards,
            selectedIds = uiState.selectedCardIds,
            isSearching = uiState.isSearchingOpponent,
            error = uiState.error,
            onToggle = duelViewModel::toggleCardSelection,
            onConfirm = duelViewModel::confirmSelection,
            onBack = duelViewModel::resetToLobby,
            modifier = modifier
        )
        DuelPhase.BATTLING -> DuelBattleScreen(
            uiState = uiState,
            onReveal = duelViewModel::revealCurrentRound,
            onNextRound = duelViewModel::nextRound,
            modifier = modifier
        )
        DuelPhase.FINISHED -> DuelResultScreen(
            result = uiState.matchResult,
            onPlayAgain = duelViewModel::startSelecting,
            onBackToLobby = duelViewModel::resetToLobby,
            modifier = modifier
        )
    }
}

@Composable
private fun DuelLobbyScreen(
    cardCount: Int,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canPlay = cardCount >= 3

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Shield,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = CosmicColors.MoonSilver.copy(alpha = 0.7f)
        )
        Text(
            text = stringResource(R.string.duel_title),
            style = MaterialTheme.typography.headlineSmall,
            color = CosmicColors.StarWhite,
            modifier = Modifier.padding(top = 20.dp)
        )
        Text(
            text = stringResource(R.string.duel_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CosmicColors.StarDim,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp)
        )
        Spacer(modifier = Modifier.height(28.dp))
        if (!canPlay) {
            Text(
                text = stringResource(R.string.duel_need_cards, 3),
                color = CosmicColors.MoonSilver,
                textAlign = TextAlign.Center
            )
        } else {
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CosmicColors.StarWhite,
                    contentColor = CosmicColors.SpaceBlack
                )
            ) {
                Text(stringResource(R.string.duel_find_opponent).uppercase())
            }
        }
    }
}

@Composable
private fun DuelSelectScreen(
    cards: List<CollectibleCard>,
    selectedIds: Set<Long>,
    isSearching: Boolean,
    error: String?,
    onToggle: (Long) -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = stringResource(R.string.duel_select_title),
            style = MaterialTheme.typography.titleMedium,
            color = CosmicColors.StarWhite
        )
        Text(
            text = stringResource(R.string.duel_select_subtitle, selectedIds.size, 3),
            style = MaterialTheme.typography.bodySmall,
            color = CosmicColors.StarDim,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(cards, key = { it.id }) { card ->
                val selected = card.id in selectedIds
                Box {
                    CollectibleCardView(
                        card = card,
                        compact = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSearching) { onToggle(card.id) }
                            .graphicsLayer { alpha = if (selected) 1f else 0.75f },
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

        if (error != null) {
            Text(
                text = duelErrorMessage(error),
                color = CosmicColors.MoonSilver,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                enabled = !isSearching,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.back), color = CosmicColors.MoonSilver)
            }
            Button(
                onClick = onConfirm,
                enabled = selectedIds.size == 3 && !isSearching,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CosmicColors.StarWhite,
                    contentColor = CosmicColors.SpaceBlack
                )
            ) {
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = CosmicColors.SpaceBlack,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.duel_fight).uppercase())
                }
            }
        }
    }
}

@Composable
private fun DuelBattleScreen(
    uiState: DuelUiState,
    onReveal: () -> Unit,
    onNextRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val result = uiState.matchResult ?: return
    val round = result.rounds.getOrNull(uiState.currentRoundIndex) ?: return
    val opponent = uiState.opponent ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.duel_round, round.roundIndex, 3),
            style = MaterialTheme.typography.titleMedium,
            color = CosmicColors.StarWhite
        )
        Text(
            text = stringResource(R.string.duel_vs, opponent.displayName),
            style = MaterialTheme.typography.bodySmall,
            color = CosmicColors.StarDim,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        ScoreBoard(
            playerWins = result.rounds.take(uiState.currentRoundIndex + if (uiState.revealRound) 1 else 0)
                .count { it.playerWonRound },
            opponentWins = result.rounds.take(uiState.currentRoundIndex + if (uiState.revealRound) 1 else 0)
                .count { !it.playerWonRound },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DuelCardSlot(
                label = stringResource(R.string.duel_you),
                card = round.playerCard,
                revealed = uiState.revealRound,
                power = round.playerPower,
                skillBonus = round.playerSkillBonus,
                won = uiState.revealRound && round.playerPower > round.opponentPower,
                modifier = Modifier.weight(1f)
            )
            DuelCardSlot(
                label = "@${opponent.handle}",
                card = round.opponentCard,
                revealed = uiState.revealRound,
                power = round.opponentPower,
                skillBonus = round.opponentSkillBonus,
                won = uiState.revealRound && round.opponentPower > round.playerPower,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (!uiState.revealRound) {
            Text(
                text = stringResource(R.string.duel_hidden_hint),
                color = CosmicColors.StarDim,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Button(
                onClick = onReveal,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CosmicColors.StarWhite,
                    contentColor = CosmicColors.SpaceBlack
                )
            ) {
                Text(stringResource(R.string.duel_reveal).uppercase())
            }
        } else {
            RoundOutcomeText(round = round)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onNextRound,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CosmicColors.StarWhite,
                    contentColor = CosmicColors.SpaceBlack
                )
            ) {
                val label = if (uiState.currentRoundIndex >= 2) {
                    stringResource(R.string.duel_show_result)
                } else {
                    stringResource(R.string.duel_next_round)
                }
                Text(label.uppercase())
            }
        }
    }
}

@Composable
private fun DuelResultScreen(
    result: DuelMatchResult?,
    onPlayAgain: () -> Unit,
    onBackToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (result == null) return

    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(600),
        label = "resultScale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when {
                        result.isDraw -> stringResource(R.string.duel_result_draw)
                        result.playerWonMatch -> stringResource(R.string.duel_result_win)
                        else -> stringResource(R.string.duel_result_lose)
                    }.uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CosmicColors.StarWhite,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = stringResource(
                        R.string.duel_final_score,
                        result.playerWins,
                        result.opponentWins
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = CosmicColors.MoonSilver,
                    modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
                )

                result.rounds.forEach { round ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                R.string.duel_round_summary,
                                round.roundIndex,
                                round.playerCard.name,
                                round.playerPower
                            ),
                            color = if (round.playerWonRound) CosmicColors.StarWhite else CosmicColors.StarDim,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${round.opponentPower}",
                            color = if (!round.playerWonRound) CosmicColors.StarWhite else CosmicColors.StarDim,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicColors.StarWhite,
                        contentColor = CosmicColors.SpaceBlack
                    )
                ) {
                    Text(stringResource(R.string.duel_play_again).uppercase())
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onBackToLobby,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.back), color = CosmicColors.MoonSilver)
                }
            }
        }
    }
}

@Composable
private fun ScoreBoard(
    playerWins: Int,
    opponentWins: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicColors.SurfaceElevated.copy(alpha = 0.6f))
            .border(1.dp, CosmicColors.Border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.duel_score_you, playerWins),
            color = CosmicColors.StarWhite,
            fontWeight = FontWeight.SemiBold
        )
        Text(text = ":", color = CosmicColors.StarDim)
        Text(
            text = stringResource(R.string.duel_score_opponent, opponentWins),
            color = CosmicColors.MoonSilver,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DuelCardSlot(
    label: String,
    card: CollectibleCard,
    revealed: Boolean,
    power: Int,
    skillBonus: Int = 0,
    won: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CosmicColors.StarDim,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (revealed) {
            CollectibleCardView(card = card, compact = true, animated = won, modifier = Modifier.fillMaxWidth())
            if (card.skills.isNotEmpty()) {
                CardSkillsSection(
                    card = card,
                    compact = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
            val shownSkillBonus = if (skillBonus > 0) skillBonus else DuelEngine.skillBonus(card) / 4
            Text(
                text = if (shownSkillBonus > 0) {
                    stringResource(R.string.duel_power_skills, power, shownSkillBonus)
                } else {
                    stringResource(R.string.duel_power, power)
                },
                color = if (won) CosmicColors.StarWhite else CosmicColors.StarDim,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        } else {
            HiddenCardBack(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun HiddenCardBack(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(160.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(CosmicColors.Nebula, CosmicColors.Surface)
                )
            )
            .border(1.5.dp, CosmicColors.BorderGlow.copy(alpha = 0.35f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "?",
            style = MaterialTheme.typography.headlineLarge,
            color = CosmicColors.MoonSilver.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RoundOutcomeText(round: DuelRoundResult) {
    val text = when {
        round.playerPower > round.opponentPower -> stringResource(
            R.string.duel_round_win,
            round.playerPower,
            round.opponentPower
        )
        round.opponentPower > round.playerPower -> stringResource(
            R.string.duel_round_lose,
            round.playerPower,
            round.opponentPower
        )
        else -> stringResource(R.string.duel_round_draw, round.playerPower)
    }
    Column(
        modifier = Modifier.padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = text,
            color = CosmicColors.MoonSilver,
            textAlign = TextAlign.Center
        )
        if (round.skillVerdict.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = round.skillVerdict,
                color = CosmicColors.StarDim,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun duelErrorMessage(code: String): String = when (code) {
    "NOT_ENOUGH_CARDS" -> stringResource(R.string.duel_need_cards, 3)
    else -> stringResource(R.string.duel_error)
}
