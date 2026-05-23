package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CjpGreenPrimary,
    secondary = CjpRustOrange,
    tertiary = CjpGoldenAccent,
    background = DarkCjpBg,
    surface = DarkCjpSurface,
    surfaceVariant = DarkCjpSurfaceVariant,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onBackground = DarkCjpText,
    onSurface = DarkCjpText
)

private val LightColorScheme = lightColorScheme(
    primary = CjpGreenPrimary,
    secondary = CjpGreenSecondary,
    tertiary = CjpGoldenAccent,
    background = LightCjpBg,
    surface = LightCjpSurface,
    surfaceVariant = LightCjpSurfaceVariant,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onBackground = LightCjpText,
    onSurface = LightCjpText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic colors to keep CJP brand intact!
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
