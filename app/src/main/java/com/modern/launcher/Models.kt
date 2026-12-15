package com.modern.launcher

import android.content.ComponentName
import androidx.compose.ui.graphics.ImageBitmap

data class AppItem(
    val pkg: String,
    val label: String,
    val component: ComponentName,
    val icon: ImageBitmap,
    /** True when the icon comes from an icon pack, which has its own shape. */
    val packed: Boolean = false
)

data class FolderItem(
    val id: String,
    val name: String,
    val pkgs: List<String>
)

/** Where an app cell is shown; decides which long-press menu items appear. */
enum class Where { HOME, DRAWER, FOLDER, DOCK }

sealed interface HomeEntry {
    val key: String

    data class App(val app: AppItem) : HomeEntry {
        override val key: String get() = app.pkg
    }

    data class Folder(val folder: FolderItem, val apps: List<AppItem>) : HomeEntry {
        override val key: String get() = "folder:" + folder.id
    }
}
