package com.findsmth.ui.quest

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.domain.model.Quest
import com.findsmth.domain.model.QuestStatus
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.appSurface
import com.findsmth.ui.viewmodel.QuestViewModel

@Composable
fun QuestTab(
    questViewModel: QuestViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by questViewModel.uiState.collectAsState()
    val total = uiState.quests.size.coerceAtLeast(1)
    val progress = uiState.completedCount.toFloat() / total

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.quests_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = CosmicColors.TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(
                    R.string.quests_progress,
                    uiState.completedCount,
                    uiState.quests.size
                ),
                style = MaterialTheme.typography.labelMedium,
                color = CosmicColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = CosmicColors.AuroraCyan,
                trackColor = CosmicColors.Divider
            )
        }

        if (uiState.quests.isEmpty()) {
            QuestEmptyState(modifier = Modifier.fillMaxSize())
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.quests, key = { it.id }) { quest ->
                    QuestItem(quest = quest)
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun QuestItem(quest: Quest) {
    val completed = quest.status == QuestStatus.COMPLETED
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .appSurface(shape = shape, elevated = !completed)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (completed) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (completed) CosmicColors.AuroraCyan else CosmicColors.TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.quest_find_object, quest.title),
                style = MaterialTheme.typography.titleSmall,
                color = CosmicColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = quest.hint,
                style = MaterialTheme.typography.bodySmall,
                color = CosmicColors.TextMuted
            )
        }
    }
}

@Composable
private fun QuestEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Flag,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            tint = CosmicColors.TextMuted
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.quests_empty),
            style = MaterialTheme.typography.titleMedium,
            color = CosmicColors.TextPrimary
        )
    }
}
