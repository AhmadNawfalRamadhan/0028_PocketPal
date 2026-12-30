package com.example.pocketpal.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SkemaTerang = lightColorScheme(
    primary = Hitam, onPrimary = Kuning,
    secondary = Hitam, onSecondary = Kuning,
    tertiary = Hitam, onTertiary = Kuning,
    background = Kuning, onBackground = Hitam,
    surface = Putih, onSurface = Hitam,
    surfaceVariant = Putih, onSurfaceVariant = Hitam,
    surfaceContainerLowest = Putih, surfaceContainerLow = Putih, surfaceContainer = Putih,
    surfaceContainerHigh = Putih, surfaceContainerHighest = Putih,
    inverseSurface = Hitam, inverseOnSurface = Kuning,
    outline = Hitam, outlineVariant = Hitam,
    error = MerahError, onError = Putih
)

private val SkemaGelap = darkColorScheme(
    primary = Kuning, onPrimary = Hitam,
    secondary = Kuning, onSecondary = Hitam,
    tertiary = Kuning, onTertiary = Hitam,
    background = Hitam, onBackground = Putih,
    surface = AbuGelap, onSurface = Putih,
    surfaceVariant = AbuGelap, onSurfaceVariant = Putih,
    surfaceContainerLowest = AbuGelap, surfaceContainerLow = AbuGelap, surfaceContainer = AbuGelap,
    surfaceContainerHigh = AbuGelap, surfaceContainerHighest = AbuGelap,
    inverseSurface = Kuning, inverseOnSurface = Hitam,
    outline = Kuning, outlineVariant = Kuning,
    error = MerahErrorTerang, onError = Hitam
)

@Composable
fun PocketPalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SkemaGelap else SkemaTerang,
        typography = Typography,
        shapes = BentukSiku,
        content = content
    )
}