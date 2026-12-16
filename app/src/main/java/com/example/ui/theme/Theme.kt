package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MasterCalcColorScheme = darkColorScheme(
    primary = AccentGreen,
    onPrimary = TextPrimary,
    primaryContainer = AccentGreenDeep,
    onPrimaryContainer = TextPrimary,
    secondary = KeySurfaceElevated,
    onSecondary = TextPrimary,
    tertiary = FunctionMint,
    background = AmoledBlack,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = KeySurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = ErrorRed,
    onError = TextPrimary
)

@Composable
fun MasterCalculatorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MasterCalcColorScheme,
        typography = Typography,
        content = content
    )
}
