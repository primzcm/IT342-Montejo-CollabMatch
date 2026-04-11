package edu.cit.montejo.collabmatch.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Clay,
    onPrimary = WarmSurface,
    primaryContainer = Sand,
    onPrimaryContainer = Ink,
    secondary = Moss,
    onSecondary = WarmSurface,
    secondaryContainer = Mist,
    onSecondaryContainer = Ink,
    tertiary = Moss,
    onTertiary = WarmSurface,
    tertiaryContainer = Mist,
    onTertiaryContainer = Ink,
    background = WarmBackground,
    onBackground = Ink,
    surface = WarmSurface,
    onSurface = Ink,
    surfaceVariant = Sand,
    onSurfaceVariant = Clay
)

@Composable
fun CollabMatchTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}

