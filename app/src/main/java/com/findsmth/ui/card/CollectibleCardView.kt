package com.findsmth.ui.card

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.findsmth.R
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.ImageScrim
import com.findsmth.ui.theme.RarityColors
import com.findsmth.ui.theme.appSurface
import java.io.File

private fun cardImageModel(photoPath: String): Any =
    if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
        photoPath
    } else {
        File(photoPath)
    }

@Composable
fun CollectibleCardView(
    card: CollectibleCard,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    animated: Boolean = false
) {
    val shape = RoundedCornerShape(14.dp)
    val accent = RarityColors.accentFor(card.rarity)
    val contentPad = if (compact) 10.dp else 14.dp

    Row(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .appSurface(shape = shape, elevated = !compact, accentTint = accent)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(accent.copy(alpha = 0.85f))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(contentPad)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 108.dp else 180.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                AsyncImage(
                    model = cardImageModel(card.photoPath),
                    contentDescription = card.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                ImageScrim(modifier = Modifier.fillMaxSize())

                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    if (card.isAiGenerated) {
                        MiniChip(
                            text = stringResource(R.string.ai_badge),
                            background = accent.copy(alpha = 0.92f),
                            textColor = CosmicColors.Background
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    MiniChip(
                        text = "${stringResource(R.string.cp)} ${card.cp}",
                        background = CosmicColors.Background.copy(alpha = 0.72f),
                        textColor = CosmicColors.TextPrimary
                    )
                }

                if (card.aiNote.isNotBlank()) {
                    AiNoteSticker(
                        note = card.aiNote,
                        compact = compact,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(if (compact) 6.dp else 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = card.name,
                style = if (compact) MaterialTheme.typography.titleSmall
                else MaterialTheme.typography.titleMedium,
                color = CosmicColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityChip(rarity = card.rarity, compact = compact)
                TypeBadge(type = card.type, compact = compact)
            }

            if (compact && card.skills.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                CardSkillsSection(card = card, compact = true)
            }

            if (!compact) {
                Spacer(modifier = Modifier.height(12.dp))
                StatBar(
                    label = stringResource(R.string.attack),
                    value = card.attack,
                    max = 300,
                    rarity = card.rarity,
                    animated = animated
                )
                Spacer(modifier = Modifier.height(6.dp))
                StatBar(
                    label = stringResource(R.string.defense),
                    value = card.defense,
                    max = 300,
                    rarity = card.rarity,
                    animated = animated
                )
                Spacer(modifier = Modifier.height(12.dp))
                CardSkillsSection(card = card, compact = false)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = card.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = CosmicColors.TextSecondary,
                    lineHeight = 18.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MiniChip(
    text: String,
    background: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color
) {
    Text(
        text = text,
        modifier = Modifier
            .background(background, RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp),
        color = textColor,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp
    )
}

@Composable
private fun RarityChip(rarity: Rarity, compact: Boolean) {
    val accent = RarityColors.accentFor(rarity)
    val shape = RoundedCornerShape(20.dp)
    Text(
        text = rarityLabel(rarity),
        modifier = Modifier
            .background(accent.copy(alpha = 0.12f), shape)
            .border(1.dp, accent.copy(alpha = 0.28f), shape)
            .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 3.dp),
        color = accent,
        fontWeight = FontWeight.Medium,
        fontSize = if (compact) 10.sp else 11.sp
    )
}

@Composable
private fun TypeBadge(type: String, compact: Boolean) {
    val shape = RoundedCornerShape(8.dp)
    Text(
        text = type,
        modifier = Modifier
            .background(CosmicColors.SurfaceOverlay.copy(alpha = 0.5f), shape)
            .border(1.dp, CosmicColors.Divider, shape)
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = 3.dp),
        color = CosmicColors.TextMuted,
        fontSize = if (compact) 10.sp else 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun StatBar(
    label: String,
    value: Int,
    max: Int,
    rarity: Rarity,
    animated: Boolean = false
) {
    val progress by animateFloatAsState(
        targetValue = value / max.toFloat(),
        animationSpec = tween(if (animated) 600 else 0),
        label = "stat"
    )
    val accent = RarityColors.accentFor(rarity)

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.width(54.dp),
            style = MaterialTheme.typography.labelMedium,
            color = CosmicColors.TextMuted
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(CosmicColors.Divider)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accent.copy(alpha = 0.85f))
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = CosmicColors.TextPrimary
        )
    }
}

@Composable
fun rarityLabel(rarity: Rarity): String = when (rarity) {
    Rarity.COMMON -> stringResource(R.string.rarity_common)
    Rarity.UNCOMMON -> stringResource(R.string.rarity_uncommon)
    Rarity.RARE -> stringResource(R.string.rarity_rare)
    Rarity.EPIC -> stringResource(R.string.rarity_epic)
    Rarity.LEGENDARY -> stringResource(R.string.rarity_legendary)
}
