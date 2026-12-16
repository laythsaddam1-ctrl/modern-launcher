package com.modern.launcher

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class MainActivity : AppCompatActivity() {

    private val vm: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Create the ViewModel (and its state) before the first composition.
        val model = vm
        setContent {
            LauncherTheme(model.themeMode, model.accent) {
                // The interface is Arabic, so it is always right-to-left.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LauncherRoot(model)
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
    CompositionLocalProvider(LocalIconStyle provides style, LocalGlass provides vm.glass) {
        LauncherContent(vm)
    }
}

@Composable
private fun LauncherContent(vm: LauncherViewModel) {
    val cs = MaterialTheme.colorScheme
    var drag by remember { mutableFloatStateOf(0f) }
    val context = LocalContext.current
    val overlay = vm.drawerOpen || vm.settingsOpen || vm.lockPageOpen ||
        vm.hiddenOpen || vm.openFolderId != null

    // Frosted-glass blur of the wallpaper behind the drawer and pages (Android 12+).
    LaunchedEffect(overlay) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context as AppCompatActivity).window.setBackgroundBlurRadius(if (overlay) 80 else 0)
        }
    }

    // Lowest priority first: Back on the home screen does nothing.
    BackHandler(enabled = true) { }
    BackHandler(enabled = vm.arranging) { vm.arranging = false }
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
            // Swipe up opens the app drawer, swipe down opens notifications.
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = {
                        val free = !vm.arranging && !vm.settingsOpen && !vm.drawerOpen &&
                            !vm.lockPageOpen && !vm.hiddenOpen
                        if (free && drag < -140f) vm.drawerOpen = true
                        if (free && drag > 140f && vm.swipeNotifications) openNotifications(context)
                    },
                    onVerticalDrag = { _, dy -> drag += dy }
                )
            }
    ) {
        val homeAlpha by animateFloatAsState(if (vm.drawerOpen) 0f else 1f, label = "home")
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = homeAlpha }) {
            HomeScreen(vm)
        }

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

/** There is no public API for this; if a phone blocks it, nothing happens. */
@SuppressLint("WrongConstant", "PrivateApi")
private fun openNotifications(context: Context) {
    runCatching {
        val service = context.getSystemService("statusbar")
        Class.forName("android.app.StatusBarManager")
            .getMethod("expandNotificationsPanel")
            .invoke(service)
    }
}
