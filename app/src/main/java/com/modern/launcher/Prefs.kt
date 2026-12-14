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
        get() = sp.getInt("iconShape", 1)
        set(value) { sp.edit().putInt("iconShape", value).apply() }

    var iconSize: Int
        get() = sp.getInt("iconSize", 56)
        set(value) { sp.edit().putInt("iconSize", value).apply() }

    var showLabels: Boolean
        get() = sp.getBoolean("showLabels", true)
        set(value) { sp.edit().putBoolean("showLabels", value).apply() }

    var columns: Int
        get() = sp.getInt("columns", 4)
        set(value) { sp.edit().putInt("columns", value).apply() }
}
