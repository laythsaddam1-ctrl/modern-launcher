package com.modern.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Tiny SharedPreferences wrapper. Everything stays on the device. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)

    var locked: Set<String>
        get() = sp.getStringSet("locked", emptySet())!!.toSet()
        set(value) { sp.edit().putStringSet("locked", value.toSet()).apply() }

    var hidden: Set<String>
        get() = sp.getStringSet("hidden", emptySet())!!.toSet()
        set(value) { sp.edit().putStringSet("hidden", value.toSet()).apply() }

    /** null until the first run, so the launcher can pick default home apps. */
    val homeRaw: List<String>?
        get() = sp.getString("home", null)?.split("\n")?.filter { it.isNotEmpty() }

    fun saveHome(value: List<String>) {
        sp.edit().putString("home", value.joinToString("\n")).apply()
    }

    var folders: List<FolderItem>
        get() = runCatching {
            val arr = JSONArray(sp.getString("folders", "[]"))
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val p = o.getJSONArray("pkgs")
                FolderItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    pkgs = (0 until p.length()).map { p.getString(it) }
                )
            }
        }.getOrDefault(emptyList())
        set(value) {
            val arr = JSONArray()
            value.forEach { f ->
                arr.put(
                    JSONObject()
                        .put("id", f.id)
                        .put("name", f.name)
                        .put("pkgs", JSONArray(f.pkgs))
                )
            }
            sp.edit().putString("folders", arr.toString()).apply()
        }

    var requireAuthForHidden: Boolean
        get() = sp.getBoolean("requireAuthForHidden", true)
        set(value) { sp.edit().putBoolean("requireAuthForHidden", value).apply() }

    var hideFromSearch: Boolean
        get() = sp.getBoolean("hideFromSearch", true)
        set(value) { sp.edit().putBoolean("hideFromSearch", value).apply() }

    var secretSearch: Boolean
        get() = sp.getBoolean("secretSearch", false)
        set(value) { sp.edit().putBoolean("secretSearch", value).apply() }

    var themeMode: Int
        get() = sp.getInt("themeMode", 0)
        set(value) { sp.edit().putInt("themeMode", value).apply() }

    var accent: Int
        get() = sp.getInt("accent", 0)
        set(value) { sp.edit().putInt("accent", value).apply() }

    var iconShape: Int
        get() = sp.getInt("iconShape", 4)
        set(value) { sp.edit().putInt("iconShape", value).apply() }

    var iconSize: Int
        get() = sp.getInt("iconSize", 56)
        set(value) { sp.edit().putInt("iconSize", value).apply() }

    var showLabels: Boolean
        get() = sp.getBoolean("showLabels", true)
        set(value) { sp.edit().putBoolean("showLabels", value).apply() }

    var clockStyle: Int
        get() = sp.getInt("clockStyle", 0)
        set(value) { sp.edit().putInt("clockStyle", value).apply() }

    var drawerEffect: Int
        get() = sp.getInt("drawerEffect", 3)
        set(value) { sp.edit().putInt("drawerEffect", value).apply() }

    var glass: Float
        get() = sp.getFloat("glass", 0.35f)
        set(value) { sp.edit().putFloat("glass", value).apply() }

    var iconPack: String
        get() = sp.getString("iconPack", "")!!
        set(value) { sp.edit().putString("iconPack", value).apply() }

    var freeLayout: Boolean
        get() = sp.getBoolean("freeLayout", false)
        set(value) { sp.edit().putBoolean("freeLayout", value).apply() }

    var swipeNotifications: Boolean
        get() = sp.getBoolean("swipeNotifications", true)
        set(value) { sp.edit().putBoolean("swipeNotifications", value).apply() }

    var showFrequent: Boolean
        get() = sp.getBoolean("showFrequent", true)
        set(value) { sp.edit().putBoolean("showFrequent", value).apply() }

    var spots: Map<String, Spot>
        get() = sp.getString("spots", "")!!.split("\n").mapNotNull { line ->
            val p = line.split("\t")
            val x = p.getOrNull(1)?.toFloatOrNull()
            val y = p.getOrNull(2)?.toFloatOrNull()
            if (x == null || y == null) null else p[0] to Spot(x, y)
        }.toMap()
        set(value) {
            val text = value.entries.joinToString("\n") { "${it.key}\t${it.value.x}\t${it.value.y}" }
            sp.edit().putString("spots", text).apply()
        }

    var launches: Map<String, Int>
        get() = sp.getString("launches", "")!!.split("\n").mapNotNull { line ->
            val p = line.split("\t")
            p.getOrNull(1)?.toIntOrNull()?.let { p[0] to it }
        }.toMap()
        set(value) {
            val text = value.entries.joinToString("\n") { "${it.key}\t${it.value}" }
            sp.edit().putString("launches", text).apply()
        }

    var columns: Int
        get() = sp.getInt("columns", 4)
        set(value) { sp.edit().putInt("columns", value).apply() }
}
