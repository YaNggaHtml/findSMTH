package com.findsmth.ui.theme.animations

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.findsmth.domain.model.Rarity
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.RarityColors

@Composable
fun CosmicScanLoader(
    modifier: Modifier = Modifier,
    scanning: Boolean = true
) {
    val divider = CosmicColors.Divider
    val accent = CosmicColors.TextSecondary
    val transition = rememberInfiniteTransition(label = "scanLoader")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "rotation"
    )

    Canvas(modifier = modifier) {
        val stroke = 2.5.dp.toPx()
        val radius = size.minDimension / 2f - stroke

        drawCircle(
            color = divider,
            radius = radius,
            center = center,
            style = Stroke(width = stroke)
        )

        if (scanning) {
            rotate(rotation, center) {
                drawArc(
                    color = accent,
                    startAngle = 0f,
                    sweepAngle = 90f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
                )
            }
        }
    }
}

@Composable
fun SparkleBurst(
    rarity: Rarity,
    modifier: Modifier = Modifier,
    active: Boolean = true
) {
    // Minimal mode — no ambient particles.
}

@Composable
fun PulsingRarityRing(
    rarity: Rarity,
    modifier: Modifier = Modifier
) {
    // Minimal mode — no pulsing rings.
}

fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCelebrationFlash(
    alpha: Float,
    color: Color = Color.White
) {
    drawRect(color = color.copy(alpha = alpha * 0.2f))
}
