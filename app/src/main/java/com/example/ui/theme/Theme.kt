package com.example.ui.theme

import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = OrganicGreen,
    onPrimary = WarmSurface,
    primaryContainer = OrganicGreenLight,
    onPrimaryContainer = OrganicGreenDark,
    secondary = GoldenHoney,
    onSecondary = CharcoalText,
    secondaryContainer = GoldenHoneyLight,
    onSecondaryContainer = OrganicGreenDark,
    background = WarmBackground,
    onBackground = CharcoalText,
    surface = WarmSurface,
    onSurface = CharcoalText,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = OliveMuted,
    error = SoftRed
)

private val DarkColorScheme = darkColorScheme(
    primary = OrganicGreenLight,
    onPrimary = OrganicGreenDark,
    primaryContainer = OrganicGreen,
    onPrimaryContainer = OrganicGreenLight,
    secondary = GoldenHoney,
    onSecondary = CharcoalText,
    secondaryContainer = OrganicGreenDark,
    onSecondaryContainer = GoldenHoneyLight,
    background = CharcoalText,
    onBackground = WarmBackground,
    surface = Color(0xFF222B23),
    onSurface = WarmBackground,
    surfaceVariant = Color(0xFF2D382E),
    onSurfaceVariant = WarmSurfaceVariant,
    error = SoftRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep it organic brand colors by default (dynamicColor = false) so it matches our design vibe
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
