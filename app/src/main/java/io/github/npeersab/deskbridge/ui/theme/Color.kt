package io.github.npeersab.deskbridge.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// DeskBridge Slate-Cobalt & Warm Amber fallback palette (used when Material You dynamic color is off or < Android 12)
val DeskBridgeLightColorScheme = lightColorScheme(
    primary = Color(0xFF1B57B8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E4FF),
    onPrimaryContainer = Color(0xFF001A43),
    secondary = Color(0xFF4F5E77),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E2FA),
    onSecondaryContainer = Color(0xFF0D1C31),
    tertiary = Color(0xFFB56600),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDDB8),
    onTertiaryContainer = Color(0xFF391D00),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF171C24),
    surface = Color(0xFFF6F8FC),
    onSurface = Color(0xFF171C24),
    surfaceVariant = Color(0xFFE0E5F0),
    onSurfaceVariant = Color(0xFF434A57),
    outline = Color(0xFF737B8B),
    outlineVariant = Color(0xFFC3CAD8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F3FA),
    surfaceContainer = Color(0xFFEAEFF7),
    surfaceContainerHigh = Color(0xFFE4E9F2),
    surfaceContainerHighest = Color(0xFFDDE3ED)
)

val DeskBridgeDarkColorScheme = darkColorScheme(
    primary = Color(0xFFAEC7FF),
    onPrimary = Color(0xFF002E6E),
    primaryContainer = Color(0xFF00439B),
    onPrimaryContainer = Color(0xFFD9E4FF),
    secondary = Color(0xFFB9C6E0),
    onSecondary = Color(0xFF233146),
    secondaryContainer = Color(0xFF39475E),
    onSecondaryContainer = Color(0xFFD5E2FA),
    tertiary = Color(0xFFFFB96B),
    onTertiary = Color(0xFF5D3200),
    tertiaryContainer = Color(0xFF834800),
    onTertiaryContainer = Color(0xFFFFDDB8),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E131B),
    onBackground = Color(0xFFE2E6F0),
    surface = Color(0xFF0E131B),
    onSurface = Color(0xFFE2E6F0),
    surfaceVariant = Color(0xFF2A313E),
    onSurfaceVariant = Color(0xFFC3CAD8),
    outline = Color(0xFF8D94A4),
    outlineVariant = Color(0xFF434A57),
    surfaceContainerLowest = Color(0xFF090D14),
    surfaceContainerLow = Color(0xFF151B25),
    surfaceContainer = Color(0xFF19202B),
    surfaceContainerHigh = Color(0xFF232B38),
    surfaceContainerHighest = Color(0xFF2E3645)
)

// Semantic status accents (not theme-critical, used for status indicators)
val ConnectedGreen = Color(0xFF22C55E)
val ConnectingAmber = Color(0xFFF59E0B)
