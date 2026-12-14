package com.modern.launcher

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LockBadge(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(20.dp)
            .background(MaterialTheme.colorScheme.inverseSurface, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.Lock,
            contentDescription = "مقفل",
            modifier = Modifier.size(12.dp),
            tint = MaterialTheme.colorScheme.inverseOnSurface
        )
    }
}

@Composable
fun AppIconView(app: AppItem, locked: Boolean) {
    val style = LocalIconStyle.current
    Box(Modifier.size(style.size)) {
        Image(
            bitmap = app.icon,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .clip(style.shape)
        )
        if (locked) {
            LockBadge(
                Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-4).dp, y = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCell(
    app: AppItem,
    vm: LauncherViewModel,
    where: Where,
    folderId: String? = null,
    showLabel: Boolean = true,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val activity = LocalContext.current as AppCompatActivity
    var menu by remember { mutableStateOf(false) }

    Box {
        Column(
            modifier
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    onClick = { vm.openApp(activity, app) },
                    onLongClick = { menu = true }
                )
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIconView(app, app.pkg in vm.locked)
            if (showLabel && LocalIconStyle.current.labels) {
                Text(
                    app.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp)
                )
            }
        }

        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            val isLocked = app.pkg in vm.locked
            DropdownMenuItem(
                text = { Text(if (isLocked) "إلغاء قفل التطبيق" else "قفل التطبيق") },
                leadingIcon = {
                    Icon(if (isLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock, null)
                },
                onClick = {
                    menu = false
                    vm.toggleLock(activity, app)
                }
            )
            DropdownMenuItem(
                text = { Text("إخفاء التطبيق") },
                leadingIcon = { Icon(Icons.Outlined.VisibilityOff, null) },
                onClick = {
                    menu = false
                    vm.hide(app.pkg)
                }
            )
            when (where) {
                Where.HOME -> DropdownMenuItem(
                    text = { Text("إزالة من الشاشة") },
                    leadingIcon = { Icon(Icons.Outlined.Delete, null) },
                    onClick = {
                        menu = false
                        vm.unpin(app.pkg)
                    }
                )
                Where.DRAWER -> if (app.pkg !in vm.home) {
                    DropdownMenuItem(
                        text = { Text("إضافة للشاشة الرئيسية") },
                        leadingIcon = { Icon(Icons.Outlined.Add, null) },
                        onClick = {
                            menu = false
                            vm.pinToHome(app.pkg)
                        }
                    )
                }
                Where.FOLDER -> if (folderId != null) {
                    DropdownMenuItem(
                        text = { Text("إخراج من المجلد") },
                        leadingIcon = { Icon(Icons.Outlined.Close, null) },
                        onClick = {
                            menu = false
                            vm.removeFromFolder(folderId, app.pkg)
                        }
                    )
                }
                Where.DOCK -> Unit
            }
            if (where == Where.HOME || where == Where.DRAWER) {
                DropdownMenuItem(
                    text = { Text("إضافة إلى مجلد") },
                    leadingIcon = { Icon(Icons.Outlined.Folder, null) },
                    onClick = {
                        menu = false
                        vm.folderTarget = app
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("معلومات التطبيق") },
                leadingIcon = { Icon(Icons.Outlined.Info, null) },
                onClick = {
                    menu = false
                    activity.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${app.pkg}")
                        )
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderCell(entry: HomeEntry.Folder, vm: LauncherViewModel) {
    var menu by remember { mutableStateOf(false) }
    val style = LocalIconStyle.current
    val mini = (style.size - 18.dp) / 2

    Box {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .combinedClickable(
                    onClick = { vm.openFolderId = entry.folder.id },
                    onLongClick = { menu = true }
                )
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = style.shape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                modifier = Modifier.size(style.size)
            ) {
                Column(
                    Modifier.padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    entry.apps.take(4).chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { a ->
                                Image(
                                    bitmap = a.icon,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(mini)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                            }
                        }
                    }
                }
            }
            Text(
                entry.folder.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp)
            )
        }

        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
                text = { Text("حذف المجلد") },
                leadingIcon = { Icon(Icons.Outlined.Delete, null) },
                onClick = {
                    menu = false
                    vm.deleteFolder(entry.folder.id)
                }
            )
        }
    }
}
