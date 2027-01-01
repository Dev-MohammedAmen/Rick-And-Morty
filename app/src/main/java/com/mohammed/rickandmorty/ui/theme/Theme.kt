package com.mohammed.rickandmorty.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Whether the app is currently drawn on dark surfaces. */
val LocalDarkTheme = staticCompositionLocalOf { true }

private val DarkColors = darkColorScheme(
    primary = PortalGreen,
    onPrimary = Void,
    primaryContainer = PortalDeep,
    onPrimaryContainer = PortalGlow,
    secondary = PlasmaCyan,
    onSecondary = Void,
    tertiary = PlasmaPink,
    onTertiary = Void,
    background = Void,
    onBackground = Starlight,
    surface = Nebula,
    onSurface = Starlight,
    surfaceVariant = NebulaHigh,
    onSurfaceVariant = StarlightDim,
    surfaceContainer = Nebula,
    surfaceContainerHigh = NebulaHigh,
    outline = Stardust,
    outlineVariant = Stardust
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF35700B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDF5AE),
    onPrimaryContainer = Color(0xFF123300),
    secondary = Color(0xFF006B77),
    onSecondary = Color.White,
    tertiary = Color(0xFFB0246A),
    onTertiary = Color.White,
    background = Daylight,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = DaylightHigh,
    onSurfaceVariant = InkDim,
    surfaceContainer = Color.White,
    surfaceContainerHigh = DaylightHigh,
    outline = DaylightLine,
    outlineVariant = DaylightLine
)

@Composable
fun RickAndMortyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
