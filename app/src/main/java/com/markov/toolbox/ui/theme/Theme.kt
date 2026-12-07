package com.markov.toolbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// M3 Expressive tonal containment: the page is `background`; grouped content sits
// on the surface-container ramp instead of using dividers or shadows.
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
    surfaceContainerLowest = Color(0xFF111315),
    surfaceContainerLow = Color(0xFF1E2226),
    surfaceContainer = Color(0xFF24282D),
    surfaceContainerHigh = Color(0xFF2B3036),
    surfaceContainerHighest = Color(0xFF343A40),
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
    surfaceContainerLowest = Color(0xFFFCFBF9),
    surfaceContainerLow = Color(0xFFF2EEE7),
    surfaceContainer = Color(0xFFEBE6DD),
    surfaceContainerHigh = Color(0xFFE1DBCF),
    surfaceContainerHighest = Color(0xFFD6CFC2),
    outline = OutlineLight,
    error = Color(0xFFB3261E)
)

// The M3E corner scale (the 1.4+ increased/xxl steps need material3 1.4).
private val MarkovShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MarkovTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MarkovTypography,
        shapes = MarkovShapes,
        content = content
    )
}