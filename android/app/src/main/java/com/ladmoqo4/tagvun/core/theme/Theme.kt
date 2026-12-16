package com.ladmoqo4.tagvun.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = darkColorScheme(
    primary = Amethyst,
    onPrimary = TextPrimary,
    primaryContainer = AmethystDeep,
    onPrimaryContainer = TextPrimary,
    secondary = Lilac,
    onSecondary = BgDeep,
    secondaryContainer = SurfaceRaised,
    onSecondaryContainer = TextSecondary,
    tertiary = AppraisalGold,
    onTertiary = BgDeep,
    background = BgBase,
    onBackground = TextPrimary,
    surface = SurfaceGlass,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    outlineVariant = BorderLight,
    error = FlawCrimson,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}
