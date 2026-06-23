package com.findsmth.ui.card

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.CosmicIconButton
import com.findsmth.ui.theme.CosmicScaffold
import com.findsmth.ui.theme.RarityColors
import kotlinx.coroutines.delay

@Composable
fun CardRevealScreen(
    card: CollectibleCard,
    questCompletedTitle: String? = null,
    onAddToCollection: () -> Unit
) {
    val scale = remember { Animatable(0.88f) }
    val alpha = remember { Animatable(0f) }
    var showButton by remember { mutableStateOf(false) }

    LaunchedEffect(card.id) {
        alpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        scale.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        delay(200)
        showButton = true
    }

    CosmicScaffold(title = revealTitle(card.rarity)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!questCompletedTitle.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.quest_completed_with, questCompletedTitle),
                    style = MaterialTheme.typography.titleSmall,
                    color = CosmicColors.AuroraCyan,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            } else if (card.rarity.ordinal >= Rarity.RARE.ordinal) {
                Text(
                    text = rarityCelebrationText(card.rarity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RarityColors.accentFor(card.rarity),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            CollectibleCardView(
                card = card,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    },
                animated = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedVisibility(
                visible = showButton,
                enter = fadeIn(tween(280)) + slideInVertically { it / 3 },
                exit = fadeOut()
            ) {
                Button(
                    onClick = onAddToCollection,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicColors.Accent,
                        contentColor = CosmicColors.Background
                    )
                ) {
                    Text(
                        text = stringResource(R.string.add_to_collection),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun CardDetailScreen(
    card: CollectibleCard,
    onBack: () -> Unit
) {
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(card.id) {
        alpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
    }

    CosmicScaffold(
        title = stringResource(R.string.card_detail),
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
                .padding(16.dp)
                .graphicsLayer { this.alpha = alpha.value },
            contentAlignment = Alignment.Center
        ) {
            CollectibleCardView(
                card = card,
                modifier = Modifier.fillMaxWidth(),
                animated = true
            )
        }
    }
}

@Composable
private fun revealTitle(rarity: Rarity): String = when (rarity) {
    Rarity.LEGENDARY -> stringResource(R.string.reveal_title_legendary)
    Rarity.EPIC -> stringResource(R.string.reveal_title_epic)
    Rarity.RARE -> stringResource(R.string.reveal_title_rare)
    else -> stringResource(R.string.reveal_title)
}

@Composable
private fun rarityCelebrationText(rarity: Rarity): String = when (rarity) {
    Rarity.LEGENDARY -> stringResource(R.string.reveal_celebration_legendary)
    Rarity.EPIC -> stringResource(R.string.reveal_celebration_epic)
    Rarity.RARE -> stringResource(R.string.reveal_celebration_rare)
    else -> ""
}
