package com.modern.launcher

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HiddenScreen(vm: LauncherViewModel) {
    var picker by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme

    Surface(Modifier.fillMaxSize(), color = cs.surface) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(Modifier.height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.hiddenOpen = false }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Spacer(Modifier.width(8.dp))
                Text("التطبيقات المخفية", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = cs.primaryContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .background(cs.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Fingerprint, null, tint = cs.onPrimary)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            "هذه الصفحة محمية بالبصمة",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onPrimaryContainer
                        )
                        Text(
                            "التطبيقات هنا لا تظهر في الشاشة الرئيسية ولا في الدرج.",
                            fontSize = 13.sp,
                            color = cs.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                "المخفية حاليًا",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(cs.surfaceContainerHigh),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                val hiddenList = vm.hiddenApps
                if (hiddenList.isEmpty()) {
                    item {
                        Text(
                            "لا توجد تطبيقات مخفية.",
                            modifier = Modifier.padding(24.dp),
                            color = cs.onSurfaceVariant
                        )
                    }
                }
                items(hiddenList, key = { it.pkg }) { app ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(app.label, modifier = Modifier.weight(1f), fontSize = 16.sp)
                        TextButton(onClick = { vm.unhide(app.pkg) }) { Text("إظهار") }
                    }
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    SettingRow("طلب البصمة لفتح هذه الصفحة", vm.requireAuthForHidden) {
                        vm.updateRequireAuth(it)
                    }
                    SettingRow("إخفاء التطبيقات من البحث", vm.hideFromSearch) {
                        vm.updateHideFromSearch(it)
                    }
                    SettingRow("فتحها بكتابة @@ في البحث", vm.secretSearch) {
                        vm.updateSecretSearch(it)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { picker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(Icons.Outlined.Add, null)
                Spacer(Modifier.width(10.dp))
                Text("إخفاء تطبيقات أخرى", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (picker) {
        AppPickerDialog(vm) { picker = false }
    }
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), fontSize = 15.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
