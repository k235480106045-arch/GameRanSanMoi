package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SnakeDarkColorScheme = darkColorScheme(
    primary = SnakeBody,
    onPrimary = OnPrimaryDark,
    primaryContainer = SnakeHead,
    onPrimaryContainer = TextPrimary,
    secondary = AccentGold,
    onSecondary = OnPrimaryDark,
    secondaryContainer = AccentGoldContainer,
    onSecondaryContainer = AccentGold,
    tertiary = FoodRed,
    onTertiary = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = OutlineStrong,
    outlineVariant = OutlineSubtle,
    error = DangerSoft,
    onError = TextPrimary,
    errorContainer = DangerContainer,
    onErrorContainer = DangerSoft,
)

private val SnakeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SnakeGameTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SnakeDarkColorScheme,
        typography = AppTypography,
        shapes = SnakeShapes,
        content = content,
    )
}
