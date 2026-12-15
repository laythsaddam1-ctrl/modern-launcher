package com.modern.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

data class IconPackInfo(val pkg: String, val label: String)

/** Actions that icon-pack apps (made for Nova, ADW, GO...) announce themselves with. */
private val PackActions = listOf(
    "org.adw.launcher.THEMES",
    "com.novalauncher.THEME",
    "com.gau.go.launcherex.theme"
)

@Suppress("DEPRECATION")
fun installedIconPacks(context: Context): List<IconPackInfo> {
    val pm = context.packageManager
    return PackActions
        .flatMap { pm.queryIntentActivities(Intent(it), PackageManager.GET_META_DATA) }
        .distinctBy { it.activityInfo.packageName }
        .map { IconPackInfo(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
}

/** Reads the pack's appfilter.xml, which maps app components to drawable names. */
class IconPack private constructor(
    private val pkg: String,
    private val res: Resources,
    private val map: Map<String, String>
) {
    @Suppress("DiscouragedApi")
    fun icon(component: ComponentName): Drawable? {
        val name = map["ComponentInfo{${component.packageName}/${component.className}}"] ?: return null
        val id = res.getIdentifier(name, "drawable", pkg)
        return if (id == 0) null else runCatching { res.getDrawable(id, null) }.getOrNull()
    }

    companion object {
        @Suppress("DiscouragedApi")
        fun load(context: Context, pkg: String): IconPack? = runCatching {
            val res = context.packageManager.getResourcesForApplication(pkg)
            val id = res.getIdentifier("appfilter", "xml", pkg)
            val map = HashMap<String, String>()
            fun read(parser: XmlPullParser) {
                while (parser.next() != XmlPullParser.END_DOCUMENT) {
                    if (parser.eventType == XmlPullParser.START_TAG && parser.name == "item") {
                        val component = parser.getAttributeValue(null, "component")
                        val drawable = parser.getAttributeValue(null, "drawable")
                        if (component != null && drawable != null) map[component] = drawable
                    }
                }
            }
            if (id != 0) {
                read(res.getXml(id))
            } else {
                res.assets.open("appfilter.xml").use { stream ->
                    val parser = XmlPullParserFactory.newInstance().newPullParser()
                    parser.setInput(stream, "UTF-8")
                    read(parser)
                }
            }
            IconPack(pkg, res, map)
        }.getOrNull()
    }
}
