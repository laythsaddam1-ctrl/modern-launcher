package com.modern.launcher

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** A spot on the home screen, both values 0..1 inside the free area (left to right). */
data class Spot(val x: Float, val y: Float)

val ShapePresetNames = listOf("بعثرة", "دائرة", "قلب", "حلزون", "نجمة", "حرف V")

fun presetSpots(preset: Int, n: Int): List<Spot> {
    if (n <= 0) return emptyList()
    val two = (2 * PI).toFloat()
    fun polar(angle: Float, r: Float) = Spot(0.5f + r * cos(angle), 0.5f + r * sin(angle))
    return when (preset) {
        0 -> {
            // Random cells plus a little jitter, so icons scatter without piling up.
            val cols = 4
            val rows = maxOf(5, (n + cols - 1) / cols)
            (0 until cols * rows).shuffled().take(n).map {
                val x = (it % cols + Random.nextFloat() * 0.5f - 0.25f) / (cols - 1)
                val y = (it / cols + Random.nextFloat() * 0.5f - 0.25f) / (rows - 1)
                Spot(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
            }
        }
        1 -> {
            val outer = if (n > 12) 12 else n
            List(n) { i ->
                if (i < outer) {
                    polar(two * i / outer - two / 4, 0.5f)
                } else {
                    polar(two * (i - outer) / (n - outer) - two / 4, 0.24f)
                }
            }
        }
        2 -> List(n) { i ->
            val t = two * i / n
            val x = 16f * sin(t).pow(3)
            val y = 13f * cos(t) - 5f * cos(2 * t) - 2f * cos(3 * t) - cos(4 * t)
            Spot(0.5f + x / 32f, (12f - y) / 29f)
        }
        3 -> List(n) { i ->
            val k = if (n == 1) 0f else i / (n - 1f)
            polar(sqrt(k) * two * 2.2f, 0.08f + 0.42f * k)
        }
        4 -> List(n) { i ->
            // Walk the ten corners of a five-pointed star at equal steps.
            val corner = { c: Int -> polar(two * c / 10 - two / 4, if (c % 2 == 0) 0.52f else 0.22f) }
            val s = 10f * i / n
            val a = corner(s.toInt())
            val b = corner(s.toInt() + 1)
            val f = s - s.toInt()
            Spot(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f)
        }
        else -> List(n) { i ->
            val k = if (n == 1) 0.5f else i / (n - 1f)
            Spot(k, 1f - kotlin.math.abs(k - 0.5f) * 2f)
        }
    }.map { Spot(it.x.coerceIn(0f, 1f), it.y.coerceIn(0f, 1f)) }
}

/** Home icons placed anywhere. While arranging, they can be dragged. */
@Composable
fun FreeHome(vm: LauncherViewModel, modifier: Modifier = Modifier) {
    val style = LocalIconStyle.current
    val entries = vm.homeEntries
    BoxWithConstraints(modifier) {
        val cellW = style.size + 16.dp
        val cellH = style.size + if (style.labels) 30.dp else 10.dp
        val density = LocalDensity.current
        val rangeX = with(density) { (maxWidth - cellW).toPx() }.coerceAtLeast(1f)
        val rangeY = with(density) { (maxHeight - cellH).toPx() }.coerceAtLeast(1f)
        val fallback = remember(entries.size) {
            List(entries.size) { i ->
                val rows = maxOf(4, (entries.size + 3) / 4)
                Spot((3 - i % 4) / 3f, (i / 4) / (rows - 1f))
            }
        }
        entries.forEachIndexed { i, entry ->
            key(entry.key) {
                val saved = vm.spots[entry.key] ?: fallback.getOrElse(i) { Spot(0.5f, 0.5f) }
                var live by remember(saved) { mutableStateOf(saved) }
                val current by rememberUpdatedState(live)
                val drag = if (vm.arranging) {
                    Modifier.pointerInput(rangeX, rangeY, saved) {
                        detectDragGestures(
                            onDragEnd = { vm.moveSpot(entry.key, current) },
                            onDrag = { change, amount ->
                                change.consume()
                                live = Spot(
                                    (live.x + amount.x / rangeX).coerceIn(0f, 1f),
                                    (live.y + amount.y / rangeY).coerceIn(0f, 1f)
                                )
                            }
                        )
                    }
                } else {
                    Modifier
                }
                Box(
                    Modifier
                        .align(AbsoluteAlignment.TopLeft)
                        .absoluteOffset {
                            IntOffset((live.x * rangeX).roundToInt(), (live.y * rangeY).roundToInt())
                        }
                        .width(cellW)
                        .then(drag),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when {
                        vm.arranging -> ArrangeCell(entry)
                        entry is HomeEntry.App -> AppCell(entry.app, vm, Where.HOME)
                        entry is HomeEntry.Folder -> FolderCell(entry, vm)
                    }
                }
            }
        }
    }
}

/** A cell that only shows the icon, so dragging does not fight with tap or long press. */
@Composable
private fun ArrangeCell(entry: HomeEntry) {
    val style = LocalIconStyle.current
    val label = when (entry) {
        is HomeEntry.App -> entry.app.label
        is HomeEntry.Folder -> entry.folder.name
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        when (entry) {
            is HomeEntry.App -> Image(
                bitmap = entry.app.icon,
                contentDescription = label,
                modifier = Modifier
                    .size(style.size)
                    .clip(if (entry.app.packed) RectangleShape else style.shape)
            )
            is HomeEntry.Folder -> Box(
                Modifier.size(style.size).glass(style.shape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Folder, label) }
        }
        if (style.labels) {
            Text(
                label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun ArrangeBar(vm: LauncherViewModel) {
    Column(
        Modifier
            .glass(RoundedCornerShape(28.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "اختر شكلًا، أو اسحب أي تطبيق إلى المكان الذي تريده",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShapePresetNames.forEachIndexed { i, name -> Pill(name) { vm.applyPreset(i) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("خلط الأماكن") { vm.shuffleHome() }
            Pill("شبكة مرتبة") { vm.useGrid() }
            Pill("تم ✓") { vm.arranging = false }
        }
    }
}

@Composable
private fun Pill(text: String, onClick: () -> Unit) {
    Text(
        text,
        modifier = Modifier
            .glass(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
    )
}
