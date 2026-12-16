package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SfLightColorScheme = lightColorScheme(
    primary = SfRoyalPurple,
    onPrimary = Color.White,
    primaryContainer = SfLavenderStart,
    onPrimaryContainer = SfDeepPurple,
    secondary = SfVioletAccent,
    onSecondary = Color.White,
    secondaryContainer = SfLavenderEnd,
    onSecondaryContainer = SfDeepPurple,
    tertiary = SfAmber,
    onTertiary = Color.White,
    tertiaryContainer = SfAmberContainer,
    onTertiaryContainer = Color(0xFF78350F),
    background = SfBackground,
    onBackground = SfTextPrimary,
    surface = SfSurface,
    onSurface = SfTextPrimary,
    surfaceVariant = SfSurfaceVariant,
    onSurfaceVariant = SfTextSecondary,
    outline = SfBorder,
    outlineVariant = SfLavenderBorder,
    error = SfErrorRed,
    onError = Color.White,
    errorContainer = SfErrorContainer,
    onErrorContainer = SfErrorRed
)

private val SfDarkColorScheme = darkColorScheme(
    primary = SfDarkPrimary,
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = SfDarkPrimaryContainer,
    onPrimaryContainer = SfLavenderStart,
    secondary = SfVioletAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3B0764),
    onSecondaryContainer = SfLavenderEnd,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    background = SfDarkBackground,
    onBackground = SfDarkTextPrimary,
    surface = SfDarkSurface,
    onSurface = SfDarkTextPrimary,
    surfaceVariant = SfDarkSurfaceVariant,
    onSurfaceVariant = SfDarkTextSecondary,
    outline = SfDarkBorder,
    outlineVariant = Color(0xFF5B21B6),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val SfShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SfCurrentAffairsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SfDarkColorScheme else SfLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = sfTypography(fontScale),
        shapes = SfShapes,
        content = content
    )
}
