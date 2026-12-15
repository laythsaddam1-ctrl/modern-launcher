package com.modern.launcher

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun AccentDot(index: Int, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val fill = if (index == 0) cs.primaryContainer else Color(AccentSeeds[index - 1])
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(fill)
            .then(
                if (selected) Modifier.border(BorderStroke(3.dp, cs.onSurface), CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (index == 0) {
            Icon(Icons.Outlined.Palette, contentDescription = "ألوان النظام", tint = cs.onPrimaryContainer)
        } else if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun open(activity: AppCompatActivity, intent: Intent) {
    runCatching { activity.startActivity(intent) }
        .onFailure { Toast.makeText(activity, "غير متوفر على هذا الجهاز", Toast.LENGTH_SHORT).show() }
}

@Composable
private fun Chips(names: List<String>, selected: Int, onPick: (Int) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        names.forEachIndexed { i, name ->
            FilterChip(selected = selected == i, onClick = { onPick(i) }, label = { Text(name) })
        }
    }
}

@Composable
private fun Toggle(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, modifier = Modifier.weight(1f), fontSize = 15.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SettingsScreen(vm: LauncherViewModel) {
    val activity = LocalContext.current as AppCompatActivity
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
                IconButton(onClick = { vm.settingsOpen = false }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Spacer(Modifier.width(8.dp))
                Text("الإعدادات", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // ---- clock ----
                SectionTitle("شكل الساعة")
                Chips(ClockStyleNames, vm.clockStyle) { vm.updateClockStyle(it) }
                Spacer(Modifier.height(12.dp))
                ClockBlock(vm.clockStyle)

                // ---- glass ----
                SectionTitle("الشفافية (مثل الآيفون)")
                Label("كثافة الزجاج: ${(vm.glass * 100).toInt()}%")
                Slider(
                    value = vm.glass,
                    onValueChange = { vm.updateGlass(it) },
                    valueRange = 0.05f..0.85f
                )

                // ---- appearance ----
                SectionTitle("المظهر")
                Label("وضع الألوان")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("تلقائي", "فاتح", "داكن").forEachIndexed { i, t ->
                        FilterChip(
                            selected = vm.themeMode == i,
                            onClick = { vm.updateThemeMode(i) },
                            label = { Text(t) }
                        )
                    }
                }
                Label("لون التطبيق")
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (i in 0..AccentSeeds.size) {
                        AccentDot(i, vm.accent == i) { vm.updateAccent(i) }
                    }
                }
                Text(
                    "الأول: ألوان خلفية الهاتف (أندرويد 12 فما فوق).",
                    modifier = Modifier.padding(top = 6.dp),
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant
                )

                // ---- icons ----
                SectionTitle("الأيقونات")
                Label("الشكل")
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconShapeNames.forEachIndexed { i, name ->
                        FilterChip(
                            selected = vm.iconShape == i,
                            onClick = { vm.updateIconShape(i) },
                            label = { Text(name) }
                        )
                    }
                }
                Label("الحجم: ${vm.iconSize}")
                Slider(
                    value = vm.iconSize.toFloat(),
                    onValueChange = { vm.updateIconSize(it.toInt()) },
                    valueRange = 40f..80f
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    vm.visibleApps.take(5).forEach { AppIconView(it, false) }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("إظهار أسماء التطبيقات", modifier = Modifier.weight(1f), fontSize = 15.sp)
                    Switch(checked = vm.showLabels, onCheckedChange = { vm.updateShowLabels(it) })
                }

                Label("حزمة أيقونات من تطبيق خارجي")
                val packs = listOf(IconPackInfo("", "الأصلية")) + vm.iconPacks
                Chips(packs.map { it.label }, packs.indexOfFirst { it.pkg == vm.iconPack }) {
                    vm.updateIconPack(packs[it].pkg)
                }
                LinkRow("تنزيل حزم أيقونات", "يفتح متجر Play. بعد التثبيت ارجع هنا واخترها.") {
                    open(activity, Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=icon+pack")))
                }

                // ---- drawer ----
                SectionTitle("قائمة التطبيقات")
                Label("حركة التقليب بين الصفحات")
                Chips(DrawerEffectNames, vm.drawerEffect) { vm.updateDrawerEffect(it) }
                Toggle("إظهار الأكثر استخدامًا", vm.showFrequent) { vm.updateShowFrequent(it) }

                // ---- home ----
                SectionTitle("الشاشة الرئيسية")
                Label("عدد الأعمدة")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4, 5).forEach { n ->
                        FilterChip(
                            selected = vm.columns == n,
                            onClick = { vm.updateColumns(n) },
                            label = { Text(n.toString().ar()) }
                        )
                    }
                }

                LinkRow("ترتيب وبعثرة التطبيقات", "أشكال جاهزة أو سحب حر لأي مكان.") {
                    vm.startArranging()
                }
                Toggle("السحب للأسفل يفتح الإشعارات", vm.swipeNotifications) {
                    vm.updateSwipeNotifications(it)
                }
                LinkRow("تغيير الخلفية", "اختيار خلفية الهاتف.") {
                    open(activity, Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "الخلفية"))
                }
                LinkRow("تعيين كلانشر افتراضي", "حتى يفتح عند ضغط زر الرئيسية.") {
                    open(activity, Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
                }

                // ---- privacy ----
                SectionTitle("الحماية والخصوصية")
                LinkRow(
                    "قفل التطبيقات",
                    "${vm.locked.size.toString().ar()} تطبيق مقفل. اضغط لاختيار التطبيقات."
                ) { vm.lockPageOpen = true }
                LinkRow(
                    "إخفاء التطبيقات",
                    "${vm.hidden.size.toString().ar()} تطبيق مخفي."
                ) { vm.openHidden(activity) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** One switch per app: turn it on to lock the app with fingerprint / device PIN. */
@Composable
fun LockAppsScreen(vm: LauncherViewModel) {
    val activity = LocalContext.current as AppCompatActivity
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
                IconButton(onClick = { vm.lockPageOpen = false }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Spacer(Modifier.width(8.dp))
                Text("قفل التطبيقات", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                "فعّل المفتاح بجانب أي تطبيق ليُطلب فتحه بالبصمة أو رمز الجهاز. لإلغاء القفل تحتاج للتحقق أيضًا.",
                modifier = Modifier.padding(vertical = 8.dp),
                fontSize = 13.sp,
                color = cs.onSurfaceVariant
            )
            LazyColumn(Modifier.weight(1f)) {
                items(vm.visibleApps, key = { it.pkg }) { app ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { vm.toggleLock(activity, app) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = null,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(LocalIconStyle.current.shape)
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(app.label, modifier = Modifier.weight(1f), fontSize = 16.sp)
                        Switch(
                            checked = app.pkg in vm.locked,
                            onCheckedChange = { vm.toggleLock(activity, app) }
                        )
                    }
                }
            }
        }
    }
}
