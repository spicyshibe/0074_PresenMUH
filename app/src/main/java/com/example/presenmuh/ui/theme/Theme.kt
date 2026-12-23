package com.example.presenmuh.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FigmaLightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = OnPrimaryWhite,
    primaryContainer = LavenderSurface,
    onPrimaryContainer = PurpleInk,
    secondary = UmyGreen,
    onSecondary = OnPrimaryWhite,
    secondaryContainer = LavenderLight,
    onSecondaryContainer = PurpleInk,
    tertiary = UmyGold,
    error = DangerRed,
    errorContainer = DangerRedBg,
    onErrorContainer = DangerRedText,
    background = WhiteBg,
    onBackground = PurpleInk,
    surface = WhiteBg,
    onSurface = PurpleInk,
    surfaceVariant = LavenderLight,
    onSurfaceVariant = MutedText,
    outline = LavenderBorder,
    outlineVariant = SubtleDivider
)

@Composable
fun PresenMUHTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FigmaLightColorScheme,
        typography = Typography,
        content = content
    )
}
