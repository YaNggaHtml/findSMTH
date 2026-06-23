package com.findsmth.ui.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findsmth.R
import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.RarityColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardSkillsSection(
    card: CollectibleCard,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (card.skills.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        if (!compact) {
            Text(
                text = stringResource(R.string.card_skills_title),
                style = MaterialTheme.typography.labelMedium,
                color = CosmicColors.TextMuted,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            card.skills.forEach { skill ->
                SkillChip(skill = skill, rarity = card.rarity, compact = compact)
            }
        }
    }
}

@Composable
fun SkillChip(
    skill: CardSkill,
    rarity: Rarity,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val accent = RarityColors.accentFor(rarity)
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .background(CosmicColors.SurfaceOverlay.copy(alpha = 0.45f), shape)
            .border(1.dp, CosmicColors.Divider, shape)
            .padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 4.dp else 5.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = skill.name,
            color = CosmicColors.TextSecondary,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "+${skill.value}",
            color = accent,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
