package com.findsmth.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.ui.card.CollectibleCardView
import com.findsmth.ui.theme.CosmicColors

@Composable
fun CollectionTab(
    cards: List<CollectibleCard>,
    onCardClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (cards.isEmpty()) {
        EmptyCollection(modifier = modifier)
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            CollectionHeader(count = cards.size)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cards, key = { it.id }) { card ->
                    FadeInCardCell(
                        card = card,
                        onClick = { onCardClick(card.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionHeader(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Text(
            text = count.toString(),
            modifier = Modifier
                .background(CosmicColors.SurfaceOverlay, RoundedCornerShape(10.dp))
                .border(1.dp, CosmicColors.Divider, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = CosmicColors.TextSecondary
        )
    }
}

@Composable
private fun FadeInCardCell(
    card: CollectibleCard,
    onClick: () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(card.id) {
        alpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
    }

    CollectibleCardView(
        card = card,
        compact = true,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
            .clickable(onClick = onClick)
    )
}

@Composable
private fun EmptyCollection(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(32.dp)
                .background(CosmicColors.Surface, RoundedCornerShape(16.dp))
                .border(1.dp, CosmicColors.Divider, RoundedCornerShape(16.dp))
                .padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = CosmicColors.TextMuted
            )
            Text(
                text = stringResource(R.string.collection_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = CosmicColors.TextPrimary,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = stringResource(R.string.collection_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = CosmicColors.TextMuted,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
