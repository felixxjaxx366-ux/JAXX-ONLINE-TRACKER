package com.jaxx.onlinetracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JaxxDarkColorScheme = darkColorScheme(
    primary = JaxxNeonPurple,
    onPrimary = JaxxWhite,
    primaryContainer = JaxxNeonPurpleDim,
    onPrimaryContainer = JaxxWhite,
    secondary = JaxxNeonPurpleBright,
    onSecondary = JaxxObsidian,
    background = JaxxObsidian,
    onBackground = JaxxWhite,
    surface = JaxxSurface,
    onSurface = JaxxWhite,
    surfaceVariant = JaxxSurfaceElevated,
    onSurfaceVariant = JaxxTextMuted,
    outline = JaxxHairline,
    outlineVariant = JaxxHairlineStrong,
    error = JaxxErrorRed,
    onError = JaxxWhite
)

@Composable
fun JaxxOnlineTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JaxxDarkColorScheme,
        typography = JaxxTypography,
        content = content
    )
}
