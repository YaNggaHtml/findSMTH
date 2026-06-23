package com.findsmth.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CosmicPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceOverlay: Color,
    val divider: Color,
    val borderSubtle: Color,
    val borderFocus: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentMuted: Color,
    val auroraCyan: Color,
    val auroraViolet: Color,
    val auroraPink: Color,
    val auroraGold: Color,
    val auroraBlue: Color,
    val starAlpha: Float,
    val topGlowAlpha: Float
)

val DarkCosmicPalette = CosmicPalette(
    background = Color(0xFF0C0C12),
    surface = Color(0xFF15151D),
    surfaceElevated = Color(0xFF1E1E28),
    surfaceOverlay = Color(0xFF252530),
    divider = Color(0xFF2E2E3A),
    borderSubtle = Color(0xFF38384A),
    borderFocus = Color(0xFF4A4A5C),
    textPrimary = Color(0xFFF2F2F7),
    textSecondary = Color(0xFFA8A8B4),
    textMuted = Color(0xFF72727E),
    accent = Color(0xFFF0F0F6),
    accentMuted = Color(0xFFB8B8C4),
    auroraCyan = Color(0xFF6ECFC8),
    auroraViolet = Color(0xFF9B8CFF),
    auroraPink = Color(0xFFE88CB8),
    auroraGold = Color(0xFFE8C060),
    auroraBlue = Color(0xFF7A9EFF),
    starAlpha = 1f,
    topGlowAlpha = 0.04f
)

val LightCosmicPalette = CosmicPalette(
    background = Color(0xFFF4F4F8),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFAFAFC),
    surfaceOverlay = Color(0xFFF0F0F5),
    divider = Color(0xFFE6E6EE),
    borderSubtle = Color(0xFFD8D8E4),
    borderFocus = Color(0xFFC4C4D0),
    textPrimary = Color(0xFF16161E),
    textSecondary = Color(0xFF5A5A68),
    textMuted = Color(0xFF8A8A98),
    accent = Color(0xFF1A1A24),
    accentMuted = Color(0xFF6B6B78),
    auroraCyan = Color(0xFF2BA89E),
    auroraViolet = Color(0xFF7B6BE8),
    auroraPink = Color(0xFFD45E96),
    auroraGold = Color(0xFFC99220),
    auroraBlue = Color(0xFF4A7AE8),
    starAlpha = 0.35f,
    topGlowAlpha = 0.06f
)

val LocalCosmicPalette = staticCompositionLocalOf { DarkCosmicPalette }

/** Theme-aware colors — read inside @Composable. */
object CosmicColors {
    private val palette: CosmicPalette
        @Composable @ReadOnlyComposable
        get() = LocalCosmicPalette.current

    val Background: Color @Composable @ReadOnlyComposable get() = palette.background
    val Surface: Color @Composable @ReadOnlyComposable get() = palette.surface
    val SurfaceElevated: Color @Composable @ReadOnlyComposable get() = palette.surfaceElevated
    val SurfaceOverlay: Color @Composable @ReadOnlyComposable get() = palette.surfaceOverlay
    val Divider: Color @Composable @ReadOnlyComposable get() = palette.divider
    val BorderSubtle: Color @Composable @ReadOnlyComposable get() = palette.borderSubtle
    val BorderFocus: Color @Composable @ReadOnlyComposable get() = palette.borderFocus
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = palette.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = palette.textSecondary
    val TextMuted: Color @Composable @ReadOnlyComposable get() = palette.textMuted
    val Accent: Color @Composable @ReadOnlyComposable get() = palette.accent
    val AccentMuted: Color @Composable @ReadOnlyComposable get() = palette.accentMuted
    val AccentSoft: Color @Composable @ReadOnlyComposable get() = palette.accentMuted

    val AuroraCyan: Color @Composable @ReadOnlyComposable get() = palette.auroraCyan
    val AuroraViolet: Color @Composable @ReadOnlyComposable get() = palette.auroraViolet
    val AuroraPink: Color @Composable @ReadOnlyComposable get() = palette.auroraPink
    val AuroraGold: Color @Composable @ReadOnlyComposable get() = palette.auroraGold
    val AuroraBlue: Color @Composable @ReadOnlyComposable get() = palette.auroraBlue

    val SpaceBlack: Color @Composable @ReadOnlyComposable get() = Background
    val DeepSpace: Color @Composable @ReadOnlyComposable get() = Surface
    val Nebula: Color @Composable @ReadOnlyComposable get() = Surface
    val StarWhite: Color @Composable @ReadOnlyComposable get() = TextPrimary
    val MoonSilver: Color @Composable @ReadOnlyComposable get() = TextSecondary
    val StarDim: Color @Composable @ReadOnlyComposable get() = TextMuted
    val CosmicGlow: Color @Composable @ReadOnlyComposable get() = TextPrimary
    val Border: Color @Composable @ReadOnlyComposable get() = Divider
    val BorderGlow: Color @Composable @ReadOnlyComposable get() = BorderSubtle
}
