package com.findsmth.ui.feed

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.domain.model.FeedDiscovery
import com.findsmth.ui.card.CollectibleCardView
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.appSurface
import com.findsmth.util.formatTimeAgo

@Composable
fun FeedScreen(
    discoveries: List<FeedDiscovery>,
    onDiscoveryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (discoveries.isEmpty()) {
        FeedEmptyState(modifier = modifier)
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.feed_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = CosmicColors.StarDim,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        items(discoveries, key = { it.id }) { discovery ->
            FeedDiscoveryItem(
                discovery = discovery,
                onClick = { onDiscoveryClick(discovery.id) }
            )
        }
    }
}

@Composable
private fun FeedDiscoveryItem(
    discovery: FeedDiscovery,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .appSurface(shape = shape, elevated = true)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            UserAvatar(name = discovery.userName)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = discovery.userName,
                    style = MaterialTheme.typography.titleSmall,
                    color = CosmicColors.StarWhite,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.discovered_by, "@${discovery.userHandle}"),
                    style = MaterialTheme.typography.bodySmall,
                    color = CosmicColors.StarDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = formatTimeAgo(context, discovery.discoveredAt),
                style = MaterialTheme.typography.labelSmall,
                color = CosmicColors.MoonSilver.copy(alpha = 0.8f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        CollectibleCardView(
            card = discovery.card,
            compact = true,
            modifier = Modifier.fillMaxWidth(),
            animated = false
        )
    }
}

@Composable
private fun UserAvatar(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString().orEmpty()
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(CosmicColors.SurfaceOverlay)
            .border(1.dp, CosmicColors.Divider, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = CosmicColors.TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FeedEmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(32.dp)
                .appSurface(shape = RoundedCornerShape(16.dp))
                .padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Public,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = CosmicColors.TextMuted
            )
            Text(
                text = stringResource(R.string.feed_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = CosmicColors.TextPrimary,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = stringResource(R.string.feed_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = CosmicColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
