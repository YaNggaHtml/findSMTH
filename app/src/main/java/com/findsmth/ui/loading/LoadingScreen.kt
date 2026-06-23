package com.findsmth.ui.loading

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.animations.CosmicScanLoader

@Composable
fun LoadingScreen(statusMessage: String? = null) {
    val subtitle = when (statusMessage) {
        "SCANNING" -> stringResource(R.string.loading_scanning)
        "THINK_SEE" -> stringResource(R.string.loading_think_see)
        "THINK_WHY" -> stringResource(R.string.loading_think_why)
        "THINK_CHECK" -> stringResource(R.string.loading_think_check)
        "THINK_DECIDE" -> stringResource(R.string.loading_think_decide)
        "CLOUD_AI" -> stringResource(R.string.loading_cloud_ai)
        "NANO_EVALUATING" -> stringResource(R.string.loading_nano_evaluating)
        "DUPLICATE_CHECK" -> stringResource(R.string.loading_duplicate_check)
        "GENERATING" -> stringResource(R.string.loading_generating)
        else -> stringResource(R.string.loading_subtitle)
    }

    val stepIndex = when (statusMessage) {
        "SCANNING", "THINK_SEE" -> 0
        "THINK_WHY", "THINK_CHECK", "CLOUD_AI", "NANO_EVALUATING" -> 1
        "THINK_DECIDE", "GENERATING", "DUPLICATE_CHECK" -> 2
        else -> 0
    }

    val progressTarget = when (statusMessage) {
        "SCANNING" -> 0.12f
        "THINK_SEE" -> 0.28f
        "THINK_WHY" -> 0.48f
        "THINK_CHECK" -> 0.65f
        "CLOUD_AI", "NANO_EVALUATING" -> 0.55f
        "THINK_DECIDE" -> 0.82f
        "GENERATING" -> 0.90f
        "DUPLICATE_CHECK" -> 0.95f
        else -> 0.20f
    }

    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(400),
        label = "progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(72.dp),
            contentAlignment = Alignment.Center
        ) {
            CosmicScanLoader(modifier = Modifier.fillMaxSize())
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.loading_title),
            style = MaterialTheme.typography.titleMedium,
            color = CosmicColors.TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = CosmicColors.TextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        LoadingStepsRow(activeStep = stepIndex)

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { progress.coerceIn(0.05f, 0.98f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = CosmicColors.AccentMuted,
            trackColor = CosmicColors.Divider
        )
    }
}

@Composable
private fun LoadingStepsRow(activeStep: Int) {
    val steps = listOf(
        stringResource(R.string.loading_step_scan),
        stringResource(R.string.loading_step_think),
        stringResource(R.string.loading_step_card)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    index == activeStep -> CosmicColors.TextPrimary
                    index < activeStep -> CosmicColors.TextSecondary
                    else -> CosmicColors.TextMuted.copy(alpha = 0.5f)
                },
                textAlign = TextAlign.Center
            )
        }
    }
}
