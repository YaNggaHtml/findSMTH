package com.findsmth.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private data class Star(val x: Float, val y: Float, val radius: Float, val alpha: Float)

@Composable
fun CosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalCosmicPalette.current
    val stars = remember(palette) {
        List(36) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                radius = Random.nextFloat() * 0.9f + 0.35f,
                alpha = (Random.nextFloat() * 0.18f + 0.06f) * palette.starAlpha
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.background,
                        palette.surface,
                        palette.background.copy(alpha = 0.98f)
                    )
                )
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = palette.topGlowAlpha),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.08f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.5f, h * 0.08f)
            )

            val starColor = if (palette.starAlpha < 0.5f) {
                palette.textMuted
            } else {
                Color.White
            }

            stars.forEach { star ->
                drawCircle(
                    color = starColor.copy(alpha = star.alpha),
                    radius = star.radius,
                    center = Offset(star.x * w, star.y * h)
                )
            }
        }
        content()
    }
}
