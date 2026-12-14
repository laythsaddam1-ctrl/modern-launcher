package com.modern.launcher

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** The open-folder popup (3-column grid). */
@Composable
fun FolderDialog(folder: FolderItem, vm: LauncherViewModel) {
    Dialog(onDismissRequest = { vm.openFolderId = null }) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(Modifier.padding(24.dp)) {
                Text(
                    folder.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.padding(8.dp))
                val items = folder.pkgs
                    .mapNotNull { pkg -> vm.apps.firstOrNull { it.pkg == pkg } }
                    .filter { it.pkg !in vm.hidden }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(items, key = { it.pkg }) { app ->
                        AppCell(app, vm, Where.FOLDER, folder.id)
                    }
                }
            }
        }
    }
}

/** "Add to folder": pick an existing folder or create a new one. */
@Composable
fun AddToFolderDialog(app: AppItem, vm: LauncherViewModel) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { vm.folderTarget = null },
        title = { Text("إضافة ${app.label} إلى مجلد") },
        text = {
            Column {
                vm.folders.forEach { f ->
                    TextButton(
                        onClick = {
                            vm.addToFolder(f.id, app.pkg)
                            vm.folderTarget = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Folder, null)
                        Spacer(Modifier.width(10.dp))
                        Text(f.name, modifier = Modifier.weight(1f))
                    }
                }
                if (vm.folders.isNotEmpty()) {
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم مجلد جديد") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    vm.createFolder(name.trim(), app.pkg)
                    vm.folderTarget = null
                }
            ) { Text("إنشاء مجلد") }
        },
        dismissButton = {
            TextButton(onClick = { vm.folderTarget = null }) { Text("إلغاء") }
        }
    )
}

/** Multi-select list used by "إخفاء تطبيقات أخرى". */
@Composable
fun AppPickerDialog(vm: LauncherViewModel, onDismiss: () -> Unit) {
    val selected = remember { mutableStateListOf<String>() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر التطبيقات التي تريد إخفاءها") },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(vm.visibleApps, key = { it.pkg }) { app ->
                    val checked = app.pkg in selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) selected.remove(app.pkg) else selected.add(app.pkg)
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Spacer(Modifier.width(12.dp))
                        Image(
                            bitmap = app.icon,
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(app.label)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected.isNotEmpty(),
                onClick = {
                    selected.forEach { vm.hide(it) }
                    onDismiss()
                }
            ) { Text("إخفاء") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
