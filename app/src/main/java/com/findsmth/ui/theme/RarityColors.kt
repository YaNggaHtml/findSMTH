package com.findsmth.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.findsmth.domain.model.Rarity

/**
 * The universal collectible-game rarity language:
 * Common (slate) → Uncommon (emerald) → Rare (azure) → Epic (violet) → Legendary (gold/holo).
 * Distinct, saturated colors so every tier reads instantly at a glance.
 */
object RarityColors {

    // Core accent per tier — the single most identifiable color.
    fun accentFor(rarity: Rarity): Color = when (rarity) {
        Rarity.COMMON -> Color(0xFF9AA3B7)
        Rarity.UNCOMMON -> Color(0xFF34D399)
        Rarity.RARE -> Color(0xFF38BDF8)
        Rarity.EPIC -> Color(0xFFB388FF)
        Rarity.LEGENDARY -> Color(0xFFFFC53D)
    }

    // Deep edge color for gradients / shadows.
    fun deepFor(rarity: Rarity): Color = when (rarity) {
        Rarity.COMMON -> Color(0xFF5B6273)
        Rarity.UNCOMMON -> Color(0xFF059669)
        Rarity.RARE -> Color(0xFF0284C7)
        Rarity.EPIC -> Color(0xFF7C3AED)
        Rarity.LEGENDARY -> Color(0xFFEA8C00)
    }

    // Bright highlight color for shimmer / glow peaks.
    fun lightFor(rarity: Rarity): Color = when (rarity) {
        Rarity.COMMON -> Color(0xFFCBD2E0)
        Rarity.UNCOMMON -> Color(0xFF8CF5C8)
        Rarity.RARE -> Color(0xFFAEE6FF)
        Rarity.EPIC -> Color(0xFFE0C8FF)
        Rarity.LEGENDARY -> Color(0xFFFFE9A6)
    }

    /** Border gradient that sweeps deep → accent → light. */
    fun gradientFor(rarity: Rarity): Brush = Brush.linearGradient(
        listOf(lightFor(rarity), accentFor(rarity), deepFor(rarity))
    )

    /** Soft surface tint placed behind a card to give it a colored aura. */
    fun auraBrush(rarity: Rarity): Brush = Brush.radialGradient(
        colors = listOf(
            accentFor(rarity).copy(alpha = 0.22f),
            accentFor(rarity).copy(alpha = 0.06f),
            Color.Transparent
        )
    )

    /**
     * Diagonal holographic sheen. Legendary gets a full rainbow band,
     * other tiers get a tinted white sweep.
     */
    fun holoBrush(rarity: Rarity, shift: Float): Brush {
        val start = Offset(shift * 1200f - 400f, 0f)
        val end = Offset(start.x + 600f, 900f)
        return if (rarity == Rarity.LEGENDARY) {
            Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x33FF6FB5),
                    Color(0x3FFFD24D),
                    Color(0x3357E6C9),
                    Color(0x338CB4FF),
                    Color.Transparent
                ),
                start = start,
                end = end
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    lightFor(rarity).copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                start = start,
                end = end
            )
        }
    }

    fun glowFor(rarity: Rarity): Color = accentFor(rarity).copy(
        alpha = when (rarity) {
            Rarity.LEGENDARY -> 0.85f
            Rarity.EPIC -> 0.7f
            Rarity.RARE -> 0.55f
            Rarity.UNCOMMON -> 0.4f
            Rarity.COMMON -> 0.25f
        }
    )
}
