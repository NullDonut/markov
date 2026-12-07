package com.markov.toolbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = SafetyOrange,
    onPrimary = OnOrange,
    primaryContainer = OrangeContainerDark,
    onPrimaryContainer = OrangeOnContainerDark,
    secondary = SteelLight,
    onSecondary = OnOrange,
    background = FoamDark,
    onBackground = SilhouetteLight,
    surface = BoardDark,
    onSurface = SilhouetteLight,
    surfaceVariant = PocketDark,
    onSurfaceVariant = MutedInkDark,
    outline = OutlineDark,
    error = Color(0xFFFF6B6B)
)

private val LightColors = lightColorScheme(
    primary = DeepOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBC8),
    onPrimaryContainer = Color(0xFF3A1500),
    secondary = SteelDark,
    onSecondary = Color.White,
    background = FoamLight,
    onBackground = InkLight,
    surface = BoardLight,
    onSurface = InkLight,
    surfaceVariant = PocketLight,
    onSurfaceVariant = MutedInkLight,
    outline = OutlineLight,
    error = Color(0xFFB3261E)
)

@Composable
fun MarkovTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MarkovTypography,
        content = content
    )
}