package com.markov.toolbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// M3 Expressive tonal containment: the page is `background`; grouped content sits
// on the surface-container ramp. Primary/secondary/tertiary carry real colour so
// the shape seats on the home board can differentiate by section.
private val DarkColors = darkColorScheme(
    primary = SafetyOrange,
    onPrimary = OnOrange,
    primaryContainer = OrangeContainerDark,
    onPrimaryContainer = OrangeOnContainerDark,
    secondary = Color(0xFF7FD1CB),
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF0E4F4B),
    onSecondaryContainer = Color(0xFF9BF1EA),
    tertiary = Color(0xFFE7B8FF),
    onTertiary = Color(0xFF4A255E),
    tertiaryContainer = Color(0xFF5F3A75),
    onTertiaryContainer = Color(0xFFF3D9FF),
    background = FoamDark,
    onBackground = SilhouetteLight,
    surface = BoardDark,
    onSurface = SilhouetteLight,
    surfaceVariant = PocketDark,
    onSurfaceVariant = MutedInkDark,
    surfaceDim = Color(0xFF111315),
    surfaceBright = Color(0xFF343A40),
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
    secondary = Color(0xFF316A66),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB6ECE7),
    onSecondaryContainer = Color(0xFF00201E),
    tertiary = Color(0xFF6A4C7D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0D8FF),
    onTertiaryContainer = Color(0xFF251432),
    background = FoamLight,
    onBackground = InkLight,
    surface = BoardLight,
    onSurface = InkLight,
    surfaceVariant = PocketLight,
    onSurfaceVariant = MutedInkLight,
    surfaceDim = Color(0xFFD6CFC2),
    surfaceBright = Color(0xFFFCFBF9),
    surfaceContainerLowest = Color(0xFFFCFBF9),
    surfaceContainerLow = Color(0xFFF2EEE7),
    surfaceContainer = Color(0xFFEBE6DD),
    surfaceContainerHigh = Color(0xFFE1DBCF),
    surfaceContainerHighest = Color(0xFFD6CFC2),
    outline = OutlineLight,
    error = Color(0xFFB3261E)
)

// The full M3E corner scale, including the increased and xxl steps.
private val MarkovShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp)
)

@Composable
fun MarkovTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        // Utility surface: standard motion for routine actions. The one expressive
        // moment (the screen transition) requests its own spec where it is used.
        motionScheme = MotionScheme.standard(),
        shapes = MarkovShapes,
        typography = MarkovTypography,
        content = content
    )
}