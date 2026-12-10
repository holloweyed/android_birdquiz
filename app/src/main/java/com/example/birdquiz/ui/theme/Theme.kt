package com.example.birdquiz.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = ForestLight,
    onPrimary = Color.White,
    secondary = ForestGreen,
    onSecondary = Color.White,
    tertiary = FeatherBrown,
    background = Sand,
    onBackground = NightBlue,
    surface = Color.White,
    onSurface = NightBlue,
    surfaceVariant = AlmostWhite,
    onSurfaceVariant = NightBlue

)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueLight,
    onPrimary = NightBlue,
    secondary = ForestGreenLight,
    onSecondary = NightBlue,
    tertiary = FeatherBrown,
    background = NightBlue,
    onBackground = Sand,
    surface = Color(0xFF1B263B),
    onSurface = Sand,
    surfaceVariant = Color(0xFF2A3B4D),
    onSurfaceVariant = Sand
)

@Composable
fun BirdquizTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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