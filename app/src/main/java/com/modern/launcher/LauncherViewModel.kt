package com.modern.launcher

import android.app.Application
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.MediaStore
import android.provider.Telephony
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val ctx: Context = application
    private val prefs = Prefs(application)

    // ---- data -------------------------------------------------------------
    var apps by mutableStateOf<List<AppItem>>(emptyList()); private set
    var dockPkgs by mutableStateOf<List<String>>(emptyList()); private set
    var home by mutableStateOf(prefs.homeRaw ?: emptyList()); private set
    var folders by mutableStateOf(prefs.folders); private set
    var locked by mutableStateOf(prefs.locked); private set
    var hidden by mutableStateOf(prefs.hidden); private set

    // ---- settings ---------------------------------------------------------
    var requireAuthForHidden by mutableStateOf(prefs.requireAuthForHidden); private set
    var hideFromSearch by mutableStateOf(prefs.hideFromSearch); private set
    var secretSearch by mutableStateOf(prefs.secretSearch); private set

    // ---- look & feel ------------------------------------------------------
    var themeMode by mutableStateOf(prefs.themeMode); private set
    var accent by mutableStateOf(prefs.accent); private set
    var iconShape by mutableStateOf(prefs.iconShape); private set
    var iconSize by mutableStateOf(prefs.iconSize); private set
    var showLabels by mutableStateOf(prefs.showLabels); private set
    var columns by mutableStateOf(prefs.columns); private set

    var clockStyle by mutableStateOf(prefs.clockStyle); private set
    var drawerEffect by mutableStateOf(prefs.drawerEffect); private set
    var glass by mutableStateOf(prefs.glass); private set
    var iconPack by mutableStateOf(prefs.iconPack); private set
    var iconPacks by mutableStateOf<List<IconPackInfo>>(emptyList()); private set
    var freeLayout by mutableStateOf(prefs.freeLayout); private set
    var spots by mutableStateOf(prefs.spots); private set
    var launches by mutableStateOf(prefs.launches); private set
    var swipeNotifications by mutableStateOf(prefs.swipeNotifications); private set
    var showFrequent by mutableStateOf(prefs.showFrequent); private set

    // ---- UI state ---------------------------------------------------------
    var arranging by mutableStateOf(false)
    var settingsOpen by mutableStateOf(false)
    var lockPageOpen by mutableStateOf(false)
    var drawerOpen by mutableStateOf(false)
    var hiddenOpen by mutableStateOf(false)
    var openFolderId by mutableStateOf<String?>(null)
    var folderTarget by mutableStateOf<AppItem?>(null)

    // ---- derived ----------------------------------------------------------
    val visibleApps: List<AppItem> get() = apps.filter { it.pkg !in hidden }
    val hiddenApps: List<AppItem> get() = apps.filter { it.pkg in hidden }

    val frequentApps: List<AppItem>
        get() = visibleApps
            .filter { (launches[it.pkg] ?: 0) > 0 }
            .sortedByDescending { launches[it.pkg] }
            .take(5)

    val dockApps: List<AppItem>
        get() {
            val byPkg = apps.associateBy { it.pkg }
            return dockPkgs.mapNotNull { byPkg[it] }.filter { it.pkg !in hidden }
        }

    val homeEntries: List<HomeEntry>
        get() {
            val byPkg = apps.associateBy { it.pkg }
            return home.mapNotNull { key ->
                if (key.startsWith("folder:")) {
                    val f = folders.firstOrNull { "folder:" + it.id == key } ?: return@mapNotNull null
                    val list = f.pkgs.filter { it !in hidden }.mapNotNull { byPkg[it] }
                    if (list.isEmpty()) null else HomeEntry.Folder(f, list)
                } else {
                    byPkg[key]?.takeIf { it.pkg !in hidden }?.let { HomeEntry.App(it) }
                }
            }
        }

    // ---- package changes --------------------------------------------------
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            reload()
        }
    }

    private var loading: Job? = null

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(ctx, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        reload()
    }

    override fun onCleared() {
        runCatching { ctx.unregisterReceiver(receiver) }
    }

    @Suppress("DEPRECATION")
    fun reload() {
        // Compose state is only touched on the main thread; the slow work runs on IO.
        val packName = prefs.iconPack
        loading?.cancel()
        loading = viewModelScope.launch {
            val (list, packs, dock) = withContext(Dispatchers.IO) {
                val pm = ctx.packageManager
                val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                val collator = Collator.getInstance(Locale("ar"))
                val pack = if (packName.isEmpty()) null else IconPack.load(ctx, packName)
                val packs = installedIconPacks(ctx)
                val list = pm.queryIntentActivities(query, 0)
                    .filter { it.activityInfo.packageName != ctx.packageName }
                    .map { ri ->
                        val component = ComponentName(ri.activityInfo.packageName, ri.activityInfo.name)
                        val custom = pack?.icon(component)
                        AppItem(
                            pkg = ri.activityInfo.packageName,
                            label = ri.loadLabel(pm).toString(),
                            component = component,
                            icon = (custom?.toBitmap(192, 192) ?: renderIcon(ri.loadIcon(pm))).asImageBitmap(),
                            packed = custom != null
                        )
                    }
                    .distinctBy { it.pkg }
                    .sortedWith(Comparator { a, b -> collator.compare(a.label, b.label) })

                val dock = resolveDock(pm).filter { p -> list.any { it.pkg == p } }
                Triple(list, packs, dock)
            }

            apps = list
            iconPacks = packs
            dockPkgs = dock

            if (prefs.homeRaw == null) {
                home = list.filter { it.pkg !in dock }.take(16).map { it.pkg }
                prefs.saveHome(home)
            }
        }
    }

    /**
     * Adaptive icons are drawn without the phone's mask (background + foreground,
     * cropped to the visible 72/108 area) so our own icon shape can be applied.
     */
    private fun renderIcon(d: Drawable): Bitmap {
        if (d is AdaptiveIconDrawable) {
            val full = Bitmap.createBitmap(216, 216, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(full)
            d.background?.let {
                it.setBounds(0, 0, 216, 216)
                it.draw(canvas)
            }
            d.foreground?.let {
                it.setBounds(0, 0, 216, 216)
                it.draw(canvas)
            }
            return Bitmap.createBitmap(full, 36, 36, 144, 144)
        }
        return d.toBitmap(144, 144)
    }

    @Suppress("DEPRECATION")
    private fun resolveDock(pm: PackageManager): List<String> {
        val out = mutableListOf<String>()
        fun add(i: Intent) {
            val p = pm.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
            // "android" means the chooser, i.e. no default app was picked.
            if (p != null && p != "android") out.add(p)
        }
        add(Intent(Intent.ACTION_DIAL))
        Telephony.Sms.getDefaultSmsPackage(ctx)?.let { out.add(it) }
        add(Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE))
        add(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
        return out.distinct()
    }

    // ---- actions ----------------------------------------------------------
    fun openApp(activity: AppCompatActivity, app: AppItem) {
        val go = {
            launches = launches + (app.pkg to (launches[app.pkg] ?: 0) + 1)
            prefs.launches = launches
            activity.startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(app.component)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            )
        }
        if (app.pkg in locked) authenticate(activity, "فتح ${app.label}", go) else go()
    }

    fun toggleLock(activity: AppCompatActivity, app: AppItem) {
        if (app.pkg in locked) {
            // Removing a lock needs authentication too.
            authenticate(activity, "إلغاء قفل ${app.label}") { updateLocked(locked - app.pkg) }
        } else {
            updateLocked(locked + app.pkg)
        }
    }

    private fun updateLocked(value: Set<String>) {
        locked = value
        prefs.locked = value
    }

    fun hide(pkg: String) {
        hidden = hidden + pkg
        prefs.hidden = hidden
    }

    fun unhide(pkg: String) {
        hidden = hidden - pkg
        prefs.hidden = hidden
    }

    fun pinToHome(pkg: String) {
        folders = folders.map { it.copy(pkgs = it.pkgs - pkg) }
        if (pkg !in home) home = home + pkg
        normalizeAndSave()
    }

    fun unpin(pkg: String) {
        home = home - pkg
        normalizeAndSave()
    }

    fun createFolder(name: String, pkg: String) {
        folders = folders.map { it.copy(pkgs = it.pkgs - pkg) }
        val id = System.currentTimeMillis().toString()
        val index = home.indexOf(pkg)
        folders = folders + FolderItem(id, name, listOf(pkg))
        home = if (index >= 0) {
            home.toMutableList().also { it[index] = "folder:$id" }
        } else {
            home + "folder:$id"
        }
        normalizeAndSave()
    }

    fun addToFolder(folderId: String, pkg: String) {
        folders = folders.map { f ->
            when {
                f.id == folderId && pkg !in f.pkgs -> f.copy(pkgs = f.pkgs + pkg)
                f.id != folderId -> f.copy(pkgs = f.pkgs - pkg)
                else -> f
            }
        }
        home = home - pkg
        normalizeAndSave()
    }

    fun removeFromFolder(folderId: String, pkg: String) {
        folders = folders.map { if (it.id == folderId) it.copy(pkgs = it.pkgs - pkg) else it }
        if (pkg !in home) home = home + pkg
        normalizeAndSave()
    }

    fun deleteFolder(folderId: String) {
        val f = folders.firstOrNull { it.id == folderId } ?: return
        val index = home.indexOf("folder:$folderId")
        val back = f.pkgs.filter { it !in home }
        home = if (index >= 0) {
            home.toMutableList().also {
                it.removeAt(index)
                it.addAll(index, back)
            }
        } else {
            home + back
        }
        folders = folders.filter { it.id != folderId }
        normalizeAndSave()
    }

    /** Drops empty folders and keeps preferences in sync. */
    private fun normalizeAndSave() {
        val empty = folders.filter { it.pkgs.isEmpty() }.map { it.id }.toSet()
        if (empty.isNotEmpty()) {
            folders = folders.filter { it.id !in empty }
            home = home.filterNot { it.startsWith("folder:") && it.removePrefix("folder:") in empty }
        }
        prefs.folders = folders
        prefs.saveHome(home)
    }

    fun openHidden(activity: AppCompatActivity) {
        if (requireAuthForHidden) {
            authenticate(activity, "التطبيقات المخفية") { hiddenOpen = true }
        } else {
            hiddenOpen = true
        }
    }

    fun goHome() {
        arranging = false
        settingsOpen = false
        lockPageOpen = false
        drawerOpen = false
        hiddenOpen = false
        openFolderId = null
        folderTarget = null
    }

    // ---- home arrangement -------------------------------------------------
    fun applyPreset(preset: Int) {
        val keys = homeEntries.map { it.key }
        spots = keys.zip(presetSpots(preset, keys.size)).toMap()
        prefs.spots = spots
        setFree(true)
    }

    fun moveSpot(key: String, spot: Spot) {
        spots = spots + (key to spot)
        prefs.spots = spots
    }

    /** Swaps icons around randomly: the order in a grid, the places in a free shape. */
    fun shuffleHome() {
        if (freeLayout && spots.isNotEmpty()) {
            val keys = homeEntries.map { it.key }.filter { it in spots }
            spots = spots + keys.zip(keys.map { spots.getValue(it) }.shuffled()).toMap()
            prefs.spots = spots
        } else {
            home = home.shuffled()
            prefs.saveHome(home)
        }
    }

    fun useGrid() = setFree(false)

    private fun setFree(value: Boolean) {
        freeLayout = value
        prefs.freeLayout = value
    }

    /** Dragging in arrange mode starts from the current places, so switch to free first. */
    fun startArranging() {
        goHome()
        setFree(true)
        arranging = true
    }

    fun updateClockStyle(v: Int) { clockStyle = v; prefs.clockStyle = v }
    fun updateDrawerEffect(v: Int) { drawerEffect = v; prefs.drawerEffect = v }
    fun updateGlass(v: Float) { glass = v; prefs.glass = v }
    fun updateIconPack(v: String) { iconPack = v; prefs.iconPack = v; reload() }
    fun updateSwipeNotifications(v: Boolean) { swipeNotifications = v; prefs.swipeNotifications = v }
    fun updateShowFrequent(v: Boolean) { showFrequent = v; prefs.showFrequent = v }

    fun updateThemeMode(v: Int) { themeMode = v; prefs.themeMode = v }
    fun updateAccent(v: Int) { accent = v; prefs.accent = v }
    fun updateIconShape(v: Int) { iconShape = v; prefs.iconShape = v }
    fun updateIconSize(v: Int) { iconSize = v; prefs.iconSize = v }
    fun updateShowLabels(v: Boolean) { showLabels = v; prefs.showLabels = v }
    fun updateColumns(v: Int) { columns = v; prefs.columns = v }

    fun updateRequireAuth(v: Boolean) {
        requireAuthForHidden = v
        prefs.requireAuthForHidden = v
    }

    fun updateHideFromSearch(v: Boolean) {
        hideFromSearch = v
        prefs.hideFromSearch = v
    }

    fun updateSecretSearch(v: Boolean) {
        secretSearch = v
        prefs.secretSearch = v
    }
}
