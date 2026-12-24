package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorAlphaOutline = OutlineNavy.copy(alpha = 0.55f)

private val TechverseDarkScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = MidnightBlack,
    primaryContainer = CyanContainer,
    onPrimaryContainer = SoftWhite,
    secondary = NeonPurple,
    onSecondary = SoftWhite,
    secondaryContainer = PurpleContainer,
    onSecondaryContainer = SoftWhite,
    tertiary = ElectricBlue,
    onTertiary = SoftWhite,
    background = MidnightBlack,
    onBackground = SoftWhite,
    surface = DeepNavy,
    onSurface = SoftWhite,
    surfaceVariant = PanelNavy,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = MidnightBlack,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = PanelNavy,
    surfaceContainerHigh = ElevatedNavy,
    surfaceContainerHighest = ElevatedNavy,
    outline = OutlineNavy,
    outlineVariant = ColorAlphaOutline,
    error = ErrorCrimson,
    onError = SoftWhite,
)

val TechverseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AkMediaTechTheme(
    content: @Composable () -> Unit,
) {
    // TECHVERSE 001 is intentionally a signature dark futuristic OS aesthetic
    MaterialTheme(
        colorScheme = TechverseDarkScheme,
        typography = Typography,
        shapes = TechverseShapes,
        content = content
    )
}
