package com.mrdben.autodishes.ui.theme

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
    primary = WarmOrange,
    onPrimary = WarmInk,
    primaryContainer = WarmOrangeContainer,
    onPrimaryContainer = Color(0xFF3C2B05),
    secondary = SageGreen,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = Color(0xFF20341D),
    tertiary = WarmBrown,
    onTertiary = Color.White,
    tertiaryContainer = WarmBrownContainer,
    onTertiaryContainer = Color(0xFF382015),
    background = Cream,
    onBackground = WarmInk,
    surface = CreamSurface,
    onSurface = WarmInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmMutedInk,
    outline = WarmOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkWarmOrange,
    onPrimary = Color(0xFF392900),
    primaryContainer = DarkWarmOrangeContainer,
    onPrimaryContainer = Color(0xFFFFE6AD),
    secondary = DarkSageGreen,
    onSecondary = Color(0xFF22351F),
    secondaryContainer = DarkSageContainer,
    onSecondaryContainer = Color(0xFFCDE5C5),
    tertiary = DarkWarmBrown,
    onTertiary = Color(0xFF46291D),
    tertiaryContainer = DarkWarmBrownContainer,
    onTertiaryContainer = Color(0xFFFFE0D1),
    background = DarkCream,
    onBackground = DarkWarmInk,
    surface = DarkCreamSurface,
    onSurface = DarkWarmInk,
    surfaceVariant = DarkWarmSurfaceVariant,
    onSurfaceVariant = DarkWarmMutedInk,
    outline = DarkWarmOutline
)

@Composable
fun AutoDishesTheme(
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
