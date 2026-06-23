package com.findsmth.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val defaultShape = RoundedCornerShape(14.dp)

/** Polished surface: soft shadow, clean border, optional rarity tint. */
@Composable
fun Modifier.appSurface(
    shape: Shape = defaultShape,
    elevated: Boolean = false,
    accentTint: Color? = null
): Modifier {
    val fill = if (elevated) CosmicColors.SurfaceElevated else CosmicColors.Surface
    val border = CosmicColors.BorderSubtle
    return this
        .shadow(
            elevation = if (elevated) 8.dp else 3.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (elevated) 0.12f else 0.08f),
            spotColor = Color.Black.copy(alpha = 0.06f)
        )
        .clip(shape)
        .background(fill)
        .then(
            if (accentTint != null) {
                Modifier.background(
                    Brush.verticalGradient(
                        listOf(accentTint.copy(alpha = 0.08f), Color.Transparent)
                    )
                )
            } else Modifier
        )
        .border(1.dp, border.copy(alpha = 0.65f), shape)
}

@Composable
fun ImageScrim(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f))
            )
        )
    )
}

@Composable
fun Modifier.cosmicCardBorder(shape: Shape = defaultShape): Modifier = this.border(
    width = 1.dp,
    color = CosmicColors.BorderSubtle.copy(alpha = 0.65f),
    shape = shape
)
