package com.lucas.solis.core.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.lucas.solis.core.model.ExternalIconPack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.util.concurrent.ConcurrentHashMap

/**
 * Discovers installed third-party Android icon packs (Google Play / F-Droid) and resolves
 * `appfilter.xml` icon mappings off the main thread with bounded RAM caching.
 */
object ExternalIconPackManager {

    private const val ICON_SIZE_PX = 96
    private const val MAX_CACHE_BYTES = 6 * 1024 * 1024 // 6 MB

    private val THEME_INTENT_ACTIONS = listOf(
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.anddoes.launcher.THEME",
        "com.teslacoilsw.launcher.THEME",
    )

    private val COMPONENT_PKG_REGEX = Regex("""ComponentInfo\{([^/\}]+)""")
    private val ITEM_TAG_REGEX = Regex("""<item\b([^>]*)/?>""", RegexOption.IGNORE_CASE)
    private val COMPONENT_ATTR_REGEX = Regex("""component\s*=\s*"([^"]+)"""", RegexOption.IGNORE_CASE)
    private val DRAWABLE_ATTR_REGEX = Regex("""drawable\s*=\s*"([^"]+)"""", RegexOption.IGNORE_CASE)

    // packPackage -> (targetPackageName -> drawableName)
    private val appFilterCache = ConcurrentHashMap<String, Map<String, String>>()

    // "$packPackage:$targetPackage" -> ImageBitmap
    private val bitmapCache = object : LruCache<String, ImageBitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            value.width * value.height * 4
    }

    private val missingKeys = ConcurrentHashMap.newKeySet<String>()

    fun peekBitmap(packPackage: String, targetPackage: String): ImageBitmap? {
        if (packPackage.isBlank() || targetPackage.isBlank()) return null
        return bitmapCache.get("$packPackage:$targetPackage")
    }

    suspend fun discoverIconPacks(context: Context): List<ExternalIconPack> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val found = LinkedHashMap<String, ExternalIconPack>()

        for (action in THEME_INTENT_ACTIONS) {
            val intent = Intent(action)
            val infos = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(intent, 0)
                }
            }.getOrDefault(emptyList())

            for (info in infos) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == context.packageName || found.containsKey(pkg)) continue
                val label = runCatching { info.loadLabel(pm)?.toString()?.trim() }
                    .getOrNull()
                    .orEmpty()
                    .ifEmpty { pkg }
                found[pkg] = ExternalIconPack(packageName = pkg, label = label)
            }
        }

        found.values.sortedBy { it.label.lowercase() }
    }

    suspend fun loadExternalPackIcon(
        context: Context,
        packPackage: String,
        targetPackage: String,
    ): ImageBitmap? {
        val baseTarget = targetPackage.substringBefore('#')
        if (packPackage.isBlank() || baseTarget.isBlank()) return null
        val cacheKey = "$packPackage:$baseTarget"
        bitmapCache.get(cacheKey)?.let { return it }
        if (cacheKey in missingKeys) return null

        return withContext(Dispatchers.IO) {
            bitmapCache.get(cacheKey)?.let { return@withContext it }
            val map = loadAppFilterForPack(context, packPackage)
            val drawableName = map[baseTarget]
            if (drawableName.isNullOrBlank()) {
                missingKeys.add(cacheKey)
                return@withContext null
            }

            val loaded = runCatching {
                val res = context.packageManager.getResourcesForApplication(packPackage)
                val resId = res.getIdentifier(drawableName, "drawable", packPackage)
                if (resId == 0) return@runCatching null
                val drawable = ResourcesCompat.getDrawable(res, resId, null) ?: return@runCatching null
                drawable.toBitmap(
                    width = ICON_SIZE_PX,
                    height = ICON_SIZE_PX,
                    config = Bitmap.Config.ARGB_8888,
                ).asImageBitmap()
            }.getOrNull()

            if (loaded != null) {
                bitmapCache.put(cacheKey, loaded)
            } else {
                missingKeys.add(cacheKey)
            }
            loaded
        }
    }

    private fun loadAppFilterForPack(context: Context, packPackage: String): Map<String, String> {
        appFilterCache[packPackage]?.let { return it }
        val parsed = runCatching {
            val res = context.packageManager.getResourcesForApplication(packPackage)
            val xmlId = res.getIdentifier("appfilter", "xml", packPackage)
            if (xmlId != 0) {
                val parser = res.getXml(xmlId)
                parseCompiledXmlPullParser(parser)
            } else {
                val raw = res.assets.open("appfilter.xml").bufferedReader().use { it.readText() }
                parseAppFilterXmlText(raw)
            }
        }.getOrDefault(emptyMap())
        appFilterCache[packPackage] = parsed
        return parsed
    }

    private fun parseCompiledXmlPullParser(parser: XmlPullParser): Map<String, String> {
        val map = LinkedHashMap<String, String>(256)
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name.equals("item", ignoreCase = true)) {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                val pkg = extractPackageFromComponent(component)
                if (pkg != null && !drawable.isNullOrBlank() && !map.containsKey(pkg)) {
                    map[pkg] = drawable.trim()
                }
            }
            event = parser.next()
        }
        return map
    }

    /**
     * Pure JVM-testable parser for plain-text `assets/appfilter.xml` icon pack manifests.
     */
    internal fun parseAppFilterXmlText(xmlContent: String): Map<String, String> {
        val map = LinkedHashMap<String, String>(256)
        for (match in ITEM_TAG_REGEX.findAll(xmlContent)) {
            val attrs = match.groupValues[1]
            val component = COMPONENT_ATTR_REGEX.find(attrs)?.groupValues?.getOrNull(1)
            val drawable = DRAWABLE_ATTR_REGEX.find(attrs)?.groupValues?.getOrNull(1)
            val pkg = extractPackageFromComponent(component)
            if (pkg != null && !drawable.isNullOrBlank() && !map.containsKey(pkg)) {
                map[pkg] = drawable.trim()
            }
        }
        return map
    }

    internal fun extractPackageFromComponent(component: String?): String? {
        if (component.isNullOrBlank()) return null
        val match = COMPONENT_PKG_REGEX.find(component) ?: return null
        return match.groupValues.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
    }
}
