package com.modern.launcher

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Icon appearance chosen in Settings. Read anywhere via LocalIconStyle. */
data class IconStyle(val shape: Shape, val size: Dp, val labels: Boolean)

val LocalIconStyle = compositionLocalOf { IconStyle(RoundedCornerShape(33), 56.dp, true) }

val IconShapeNames = listOf("دائرة", "مربع مدور", "مربع", "قطرة", "آيفون")

fun shapeFor(index: Int): Shape = when (index) {
    0 -> CircleShape
    1 -> RoundedCornerShape(33)
    2 -> RoundedCornerShape(12)
    3 -> RoundedCornerShape(50, 50, 12, 50)
    else -> RoundedCornerShape(23)
}

/** Accent colors offered in Settings. Index 0 means "system / wallpaper colors". */
val AccentSeeds: List<Long> = listOf(
    0xFF4F5BD5, 0xFF00796B, 0xFF2E7D32, 0xFFEF6C00,
    0xFFD81B60, 0xFF7B1FA2, 0xFFC62828, 0xFF1565C0
)
