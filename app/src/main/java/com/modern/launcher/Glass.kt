package com.modern.launcher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** How solid the glass panels are (0 = clear, 1 = solid). Chosen in Settings. */
val LocalGlass = compositionLocalOf { 0.35f }

/** iPhone-like translucent panel: a light tint with a thin bright edge. */
fun Modifier.glass(shape: Shape): Modifier = composed {
    val alpha = LocalGlass.current
    val tint = glassTint()
    this
        .clip(shape)
        .background(tint.copy(alpha = alpha))
        .border(
            BorderStroke(
                1.dp,
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f))
                )
            ),
            shape
        )
}

@Composable
fun glassTint(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color.White else Color(0xFF1C1C22)
