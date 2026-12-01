package com.example.dogbreeds.ui.theme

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
    primary = BarkBrown,
    onPrimary = Cream,
    primaryContainer = Sand,
    onPrimaryContainer = BarkBrownDark,
    secondary = Amber,
    onSecondary = Cream,
    secondaryContainer = Color(0xFFFFDDB3),
    onSecondaryContainer = BarkBrownDark,
    tertiary = Sage,
    onTertiary = Cream,
    background = Cream,
    onBackground = Charcoal,
    surface = Cream,
    onSurface = Charcoal,
    surfaceVariant = Sand,
    onSurfaceVariant = DeepSand
)

private val DarkColorScheme = darkColorScheme(
    primary = AmberDark,
    onPrimary = BarkBrownDark,
    primaryContainer = DeepSand,
    onPrimaryContainer = Sand,
    secondary = SageDark,
    onSecondary = Charcoal,
    secondaryContainer = Sage,
    onSecondaryContainer = Cream,
    tertiary = AmberDark,
    onTertiary = Charcoal,
    background = Charcoal,
    onBackground = Cream,
    surface = Charcoal,
    onSurface = Cream,
    surfaceVariant = DeepSand,
    onSurfaceVariant = Sand
)

@Composable
fun DogBreedsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
