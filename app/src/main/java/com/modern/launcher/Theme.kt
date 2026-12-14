package com.modern.launcher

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

private val FallbackLight = lightColorScheme(
    primary = Color(0xFF4F5BD5),
    secondary = Color(0xFF5B5D72),
    background = Color(0xFFF6F3FB),
    surface = Color(0xFFF6F3FB)
)

private val FallbackDark = darkColorScheme(
    primary = Color(0xFFBCC2FF),
    secondary = Color(0xFFC4C5DD),
    background = Color(0xFF12132A),
    surface = Color(0xFF12132A)
)

/** Material You colors on Android 12+, a fixed indigo palette below that. */
@Composable
fun LauncherTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> FallbackDark
        else -> FallbackLight
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
