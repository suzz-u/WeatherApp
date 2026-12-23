package com.example.weatherforecast.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Primary = Color(0xFF0B74D6)
private val OnPrimary = Color(0xFFFFFFFF)
private val PrimaryContainer = Color(0xFFD3E8FB)
private val OnPrimaryContainer = Color(0xFF0A3552)
private val Secondary = Color(0xFF3C7EA8)
private val SecondaryContainer = Color(0xFFDEE9F4)
private val OnSecondaryContainer = Color(0xFF24485E)
private val Surface = Color(0xFFFCF3DA)
private val SurfaceVariant = Color(0xFFF2E6C6)

private val DarkPrimary = Color(0xFF4DA3FF)
private val DarkOnPrimary = Color(0xFF05243F)
private val DarkPrimaryContainer = Color(0xFF0E3F66)
private val DarkOnPrimaryContainer = Color(0xFFD3E8FB)
private val DarkSurface = Color(0xFF000000)
private val DarkSurfaceVariant = Color(0xFF262626)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    surface = Surface,
    surfaceVariant = SurfaceVariant,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = Secondary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = Color(0xFFDDE5F3),
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
)

@Composable
fun WeatherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        content = content,
    )
}
