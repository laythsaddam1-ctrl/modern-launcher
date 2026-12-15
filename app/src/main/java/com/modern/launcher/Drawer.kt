package com.modern.launcher

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs

val DrawerEffectNames = listOf("انزلاق", "مكعب", "باب منقلب", "حلقة", "دولاب")

/**
 * @param x where the page is on screen: 0 = centred, -1 = one screen to the left, 1 = right.
 */
private fun GraphicsLayerScope.pageEffect(effect: Int, x: Float) {
    val away = abs(x).coerceAtMost(1f)
    cameraDistance = 16f * density
    when (effect) {
        1 -> {
            transformOrigin = TransformOrigin(if (x < 0) 1f else 0f, 0.5f)
            rotationY = 90f * x.coerceIn(-1f, 1f)
        }
        2 -> {
            translationX = -x * size.width
            rotationY = 180f * x.coerceIn(-1f, 1f)
            alpha = if (away < 0.5f) 1f else 0f
        }
        3 -> {
            translationX = -x * size.width * 0.3f
            rotationY = -55f * x.coerceIn(-1f, 1f)
            scaleX = 1f - 0.35f * away
            scaleY = 1f - 0.35f * away
            alpha = 1f - 0.6f * away
        }
        4 -> {
            transformOrigin = TransformOrigin(0.5f, 1.4f)
            translationX = -x * size.width
            rotationZ = 50f * x.coerceIn(-1f, 1f)
            alpha = 1f - away
        }
    }
}

@Composable
fun DrawerScreen(vm: LauncherViewModel) {
    val activity = LocalContext.current as AppCompatActivity
    var query by remember { mutableStateOf("") }
    var pull by remember { mutableFloatStateOf(0f) }

    // Optional secret code: typing "@@" in the search box opens the hidden-apps page.
    LaunchedEffect(query) {
        if (vm.secretSearch && query.trim() == "@@") {
            query = ""
            vm.openHidden(activity)
        }
    }

    val q = query.trim()

    Box(
        Modifier
            .fillMaxSize()
            .background(glassTint().copy(alpha = (LocalGlass.current + 0.4f).coerceAtMost(1f)))
            // Swipe down to close.
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { pull = 0f },
                    onDragEnd = { if (pull > 140f) vm.drawerOpen = false },
                    onVerticalDrag = { _, dy -> pull += dy }
                )
            }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("ابحث في التطبيقات") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    shape = CircleShape,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { vm.settingsOpen = true }) {
                    Icon(Icons.Outlined.Settings, contentDescription = "الإعدادات")
                }
            }
            Spacer(Modifier.height(12.dp))

            if (q.isEmpty()) {
                if (vm.showFrequent && vm.frequentApps.isNotEmpty()) {
                    Text("الأكثر استخدامًا", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        vm.frequentApps.take(vm.columns).forEach {
                            AppCell(it, vm, Where.DOCK, modifier = Modifier.width(72.dp))
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                PagedApps(vm, Modifier.weight(1f))
            } else {
                val pool = if (vm.hideFromSearch) vm.visibleApps else vm.apps
                LazyVerticalGrid(
                    columns = GridCells.Fixed(vm.columns),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(pool.filter { it.label.contains(q, ignoreCase = true) }, key = { it.pkg }) {
                        AppCell(it, vm, Where.DRAWER)
                    }
                }
                FilledTonalButton(
                    onClick = {
                        val url = "https://www.google.com/search?q=" + Uri.encode(q)
                        runCatching {
                            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ابحث على الويب عن «$q»") }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PagedApps(vm: LauncherViewModel, modifier: Modifier) {
    val style = LocalIconStyle.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val cellH = style.size + if (style.labels) 40.dp else 18.dp
        val rows = ((maxHeight - 24.dp) / cellH).toInt().coerceAtLeast(1)
        val pages = vm.visibleApps.chunked(rows * vm.columns)
        val state = rememberPagerState { pages.size }

        HorizontalPager(state = state, modifier = Modifier.fillMaxSize()) { page ->
            Column(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val offset = state.currentPage - page + state.currentPageOffsetFraction
                        pageEffect(vm.drawerEffect, if (rtl) offset else -offset)
                    }
            ) {
                pages.getOrNull(page).orEmpty().chunked(vm.columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(cellH)) {
                        row.forEach { app ->
                            Box(Modifier.weight(1f)) { AppCell(app, vm, Where.DRAWER) }
                        }
                        repeat(vm.columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        if (pages.size > 1) {
            Row(
                Modifier.align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(pages.size) { i ->
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = if (i == state.currentPage) 0.9f else 0.3f
                                ),
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}
