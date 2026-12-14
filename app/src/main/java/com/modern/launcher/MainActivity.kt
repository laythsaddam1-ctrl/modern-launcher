package com.modern.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class MainActivity : AppCompatActivity() {

    private val vm: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LauncherTheme(vm.themeMode, vm.accent) {
                // The interface is Arabic, so it is always right-to-left.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LauncherRoot(vm)
                }
            }
        }
    }

    /** Pressing the Home button while the launcher is open comes here. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        vm.goHome()
    }
}

@Composable
fun LauncherRoot(vm: LauncherViewModel) {
    val style = IconStyle(shapeFor(vm.iconShape), vm.iconSize.dp, vm.showLabels)
    CompositionLocalProvider(LocalIconStyle provides style) {
        LauncherContent(vm)
    }
}

@Composable
private fun LauncherContent(vm: LauncherViewModel) {
    val cs = MaterialTheme.colorScheme
    var drag by remember { mutableFloatStateOf(0f) }

    // Lowest priority first: Back on the home screen does nothing.
    BackHandler(enabled = true) { }
    BackHandler(enabled = vm.drawerOpen) { vm.drawerOpen = false }
    BackHandler(enabled = vm.openFolderId != null) { vm.openFolderId = null }
    BackHandler(enabled = vm.settingsOpen) { vm.settingsOpen = false }
    BackHandler(enabled = vm.lockPageOpen) { vm.lockPageOpen = false }
    BackHandler(enabled = vm.hiddenOpen) { vm.hiddenOpen = false }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        cs.background.copy(alpha = 0.72f),
                        cs.background.copy(alpha = 0.38f)
                    )
                )
            )
            // Swipe up anywhere that isn't scrolling to open the app drawer.
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = { if (drag < -140f) vm.drawerOpen = true },
                    onVerticalDrag = { _, dy -> drag += dy }
                )
            }
    ) {
        HomeScreen(vm)

        AnimatedVisibility(
            visible = vm.drawerOpen,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            DrawerScreen(vm)
        }

        AnimatedVisibility(visible = vm.settingsOpen, enter = fadeIn(), exit = fadeOut()) {
            SettingsScreen(vm)
        }

        AnimatedVisibility(visible = vm.lockPageOpen, enter = fadeIn(), exit = fadeOut()) {
            LockAppsScreen(vm)
        }

        AnimatedVisibility(
            visible = vm.hiddenOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            HiddenScreen(vm)
        }

        vm.openFolderId?.let { id ->
            vm.folders.firstOrNull { it.id == id }?.let { FolderDialog(it, vm) }
        }
        vm.folderTarget?.let { AddToFolderDialog(it, vm) }
    }
}
