package com.modern.launcher

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

private fun seededScheme(seed: Color, dark: Boolean): ColorScheme {
    val white = Color.White
    val black = Color.Black
    return if (!dark) {
        lightColorScheme(
            primary = seed,
            onPrimary = Color.White,
            primaryContainer = lerp(seed, white, 0.82f),
            onPrimaryContainer = lerp(seed, black, 0.6f),
            secondary = lerp(seed, Color(0xFF5B5D72), 0.5f),
            background = lerp(seed, white, 0.94f),
            onBackground = Color(0xFF1B1B22),
            surface = lerp(seed, white, 0.94f),
            onSurface = Color(0xFF1B1B22),
            surfaceVariant = lerp(seed, white, 0.86f),
            onSurfaceVariant = Color(0xFF44464F),
            surfaceContainerHigh = lerp(seed, white, 0.88f),
            inverseSurface = Color(0xFF303036),
            inverseOnSurface = Color(0xFFF2F0F7)
        )
    } else {
        darkColorScheme(
            primary = lerp(seed, white, 0.55f),
            onPrimary = lerp(seed, black, 0.7f),
            primaryContainer = lerp(seed, black, 0.55f),
            onPrimaryContainer = lerp(seed, white, 0.8f),
            secondary = lerp(seed, white, 0.6f),
            background = lerp(seed, black, 0.88f),
            onBackground = Color(0xFFE4E1E9),
            surface = lerp(seed, black, 0.88f),
            onSurface = Color(0xFFE4E1E9),
            surfaceVariant = lerp(seed, black, 0.75f),
            onSurfaceVariant = Color(0xFFC6C5D0),
            surfaceContainerHigh = lerp(seed, black, 0.78f),
            inverseSurface = Color(0xFFE4E1E9),
            inverseOnSurface = Color(0xFF303036)
        )
    }
}

/**
 * @param themeMode 0 = follow system, 1 = light, 2 = dark
 * @param accent 0 = system (Material You on Android 12+), 1..8 = fixed colors from AccentSeeds
 */
@Composable
fun LauncherTheme(themeMode: Int, accent: Int, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val scheme = if (accent == 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        val seedIndex = if (accent in 1..AccentSeeds.size) accent - 1 else 0
        seededScheme(Color(AccentSeeds[seedIndex]), dark)
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
