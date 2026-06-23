package com.findsmth.ui.feed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.domain.model.FeedDiscovery
import com.findsmth.domain.model.Rarity
import com.findsmth.ui.card.CollectibleCardView
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.CosmicIconButton
import com.findsmth.ui.theme.CosmicScaffold
import com.findsmth.util.formatTimeAgo

@Composable
fun FeedDetailScreen(
    discovery: FeedDiscovery,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    CosmicScaffold(
        title = stringResource(R.string.feed_detail_title),
        navigationIcon = {
            CosmicIconButton(
                onClick = onBack,
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = discovery.userName,
                style = MaterialTheme.typography.titleMedium,
                color = CosmicColors.StarWhite,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(
                    R.string.feed_detail_meta,
                    "@${discovery.userHandle}",
                    formatTimeAgo(context, discovery.discoveredAt)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = CosmicColors.StarDim
            )

            Spacer(modifier = Modifier.height(16.dp))

            CollectibleCardView(
                card = discovery.card,
                modifier = Modifier.fillMaxWidth(),
                animated = discovery.card.rarity.ordinal >= Rarity.EPIC.ordinal
            )
        }
    }
}
