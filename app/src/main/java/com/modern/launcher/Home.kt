package com.modern.launcher

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(vm: LauncherViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.startArranging() }) {
                Icon(
                    Icons.Outlined.Shuffle,
                    contentDescription = "ترتيب وبعثرة",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { vm.settingsOpen = true }) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "الإعدادات",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        if (!vm.arranging) {
            ClockBlock(vm.clockStyle)
            Spacer(Modifier.height(20.dp))
        }

        if (vm.freeLayout) {
            FreeHome(vm, Modifier.weight(1f).fillMaxWidth())
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(vm.columns),
                modifier = Modifier.weight(1f),
                userScrollEnabled = false,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(vm.homeEntries, key = { it.key }) { entry ->
                    when (entry) {
                        is HomeEntry.App -> AppCell(entry.app, vm, Where.HOME)
                        is HomeEntry.Folder -> FolderCell(entry, vm)
                    }
                }
            }
        }

        if (vm.arranging) {
            ArrangeBar(vm)
        } else {
            SearchPill { vm.drawerOpen = true }
            Spacer(Modifier.height(14.dp))
            Dock(vm)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun SearchPill(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .glass(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.width(12.dp))
        Text(
            "ابحث في الجهاز أو على الويب",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun Dock(vm: LauncherViewModel) {
    Row(
        Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(34.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        vm.dockApps.forEach { app ->
            AppCell(app, vm, Where.DOCK, showLabel = false, modifier = Modifier)
        }
    }
}
