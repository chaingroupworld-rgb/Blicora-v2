package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val StandardDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = BlicoraTextMain,
    surface = DarkSurface,
    onSurface = BlicoraTextMain,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = BlicoraTextMuted,
    outline = DarkOutline
)

private val StandardLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

data class BlicoraPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceGlass: Color,
    val border: Color,
    val textMain: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color
)

val LocalBlicoraPalette = compositionLocalOf {
    BlicoraPalette(
        isDark = false,
        background = LightBackground,
        surface = LightSurface,
        surfaceGlass = LightSurface,
        border = LightOutline,
        textMain = LightOnBackground,
        textMuted = LightOnSurfaceVariant,
        accent = LightPrimary,
        onAccent = LightOnPrimary
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // false: Normal Light (White), true: Normal Dark (Black)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StandardDarkColorScheme else StandardLightColorScheme

    val palette = if (darkTheme) {
        BlicoraPalette(
            isDark = true,
            background = BlicoraVoidBg,
            surface = BlicoraSurfaceCard,
            surfaceGlass = BlicoraSurfaceGlass,
            border = BlicoraBorderSubtle,
            textMain = BlicoraTextMain,
            textMuted = BlicoraTextMuted,
            accent = DarkPrimary,
            onAccent = DarkOnPrimary
        )
    } else {
        BlicoraPalette(
            isDark = false,
            background = LightBackground,
            surface = LightSurface,
            surfaceGlass = LightSurface,
            border = LightOutline,
            textMain = LightOnBackground,
            textMuted = LightOnSurfaceVariant,
            accent = LightPrimary,
            onAccent = LightOnPrimary
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalBlicoraPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
