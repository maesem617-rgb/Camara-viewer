package com.maese.cameraviewer.ui.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

// Dark theme only (see docs/design.md).
@OptIn(ExperimentalTvMaterial3Api::class)
private val GraphiteAmberColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = OnAccent,
    primaryContainer = Accent,
    onPrimaryContainer = OnAccent,
    secondary = Field,
    onSecondary = TextPrimary,
    secondaryContainer = Field,
    onSecondaryContainer = TextPrimary,
    tertiary = Connected,
    onTertiary = OnAccent,
    background = Background,
    onBackground = TextPrimary,
    surface = Panel,
    onSurface = TextPrimary,
    surfaceVariant = Field,
    onSurfaceVariant = TextSecondary,
    inverseSurface = TextPrimary,
    inverseOnSurface = Background,
    border = BorderStrong,
    borderVariant = BorderSubtle,
    error = Live,
    onError = OnAccent,
    scrim = OverlayBackground,
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun CamaraViewerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GraphiteAmberColorScheme,
        typography = Typography,
        content = content,
    )
}
