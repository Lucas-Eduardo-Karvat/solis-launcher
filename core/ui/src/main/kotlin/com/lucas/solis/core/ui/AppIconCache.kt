package com.lucas.solis.core.ui

import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.UserManager
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.min

/**
 * Process-wide bounded off-main-thread cache for rasterized app icon bitmaps (96×96) and
 * extracted vibrant accent colors so scrolling and alphabet scrubbing never invoke
 * PackageManager IPC or Drawable.toBitmap() on the UI thread.
 */
object AppIconCache {

    private const val ICON_BITMAP_SIZE_PX = 96
    private const val MAX_CACHE_BYTES = 8 * 1024 * 1024 // 8 MB (~220 crisp 96×96 ARGB_8888 icons)

    private val bitmapCache = object : LruCache<String, ImageBitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            value.width * value.height * 4
    }

    private val accentCache = ConcurrentHashMap<String, Color>(256)
    private val attemptedPackages = ConcurrentHashMap.newKeySet<String>()

    fun peekBitmap(packageName: String): ImageBitmap? {
        if (packageName.isEmpty()) return null
        return bitmapCache.get(packageName)
    }

    fun peekAccent(packageName: String): Color? {
        if (packageName.isEmpty()) return null
        return accentCache[packageName]
    }

    fun invalidate(packageName: String) {
        if (packageName.isEmpty()) return
        bitmapCache.remove(packageName)
        accentCache.remove(packageName)
        attemptedPackages.remove(packageName)
    }

    /**
     * Loads and rasterizes the native app icon + extracts its vibrant accent color entirely
     * on [Dispatchers.IO]. Safe to call concurrently from multiple list items.
     */
    suspend fun loadIconData(
        context: Context,
        packageName: String,
    ): Pair<ImageBitmap?, Color?> {
        if (packageName.isEmpty()) return null to null
        val cachedBmp = bitmapCache.get(packageName)
        val cachedAccent = accentCache[packageName]
        if (cachedBmp != null && cachedAccent != null) {
            return cachedBmp to cachedAccent
        }

        return withContext(Dispatchers.IO) {
            val recheckedBmp = bitmapCache.get(packageName)
            val recheckedAccent = accentCache[packageName]
            if (recheckedBmp != null && recheckedAccent != null) {
                return@withContext recheckedBmp to recheckedAccent
            }

            val drawable = runCatching {
                val hashIdx = packageName.indexOf('#')
                if (hashIdx > 0) {
                    val basePkg = packageName.substring(0, hashIdx)
                    val serial = packageName.substring(hashIdx + 1).toLongOrNull()
                    val la = context.getSystemService(LauncherApps::class.java)
                    val um = context.getSystemService(UserManager::class.java)
                    val user = if (serial != null && um != null) um.getUserForSerialNumber(serial) else null
                    val activityInfo = if (la != null && user != null) {
                        la.getActivityList(basePkg, user).firstOrNull()
                    } else {
                        null
                    }
                    activityInfo?.getBadgedIcon(0) ?: context.packageManager.getApplicationIcon(basePkg)
                } else {
                    context.packageManager.getApplicationIcon(packageName)
                }
            }.getOrNull()

            if (drawable == null) {
                attemptedPackages.add(packageName)
                return@withContext recheckedBmp to recheckedAccent
            }

            val bitmap = recheckedBmp ?: runCatching {
                drawable.toBitmap(
                    width = ICON_BITMAP_SIZE_PX,
                    height = ICON_BITMAP_SIZE_PX,
                    config = Bitmap.Config.ARGB_8888,
                ).asImageBitmap()
            }.getOrNull()?.also { bitmapCache.put(packageName, it) }

            val accent = recheckedAccent ?: sampleVibrantAccent(drawable)?.also {
                accentCache[packageName] = it
            }

            attemptedPackages.add(packageName)
            bitmap to accent
        }
    }

    /**
     * Gently pre-warms icon bitmaps and accent colors off the main thread so switching styles
     * or scrubbing the alphabet hits O(1) RAM cache immediately.
     */
    suspend fun prewarm(
        context: Context,
        packageNames: List<String>,
        limit: Int = 60,
    ) = withContext(Dispatchers.IO) {
        var count = 0
        for (pkg in packageNames) {
            if (count >= limit) break
            if (pkg.isEmpty() || pkg in attemptedPackages) continue
            loadIconData(context, pkg)
            count++
        }
    }

    private fun sampleVibrantAccent(drawable: Drawable): Color? = runCatching {
        val bmp = drawable.toBitmap(width = 24, height = 24, config = Bitmap.Config.ARGB_8888)
        var bestColor: Color? = null
        var bestScore = 0f
        for (y in 4 until 20 step 2) {
            for (x in 4 until 20 step 2) {
                val px = bmp.getPixel(x, y)
                val a = (px ushr 24) and 0xFF
                if (a < 180) continue
                val r = ((px ushr 16) and 0xFF) / 255f
                val g = ((px ushr 8) and 0xFF) / 255f
                val b = (px and 0xFF) / 255f
                val mx = max(r, max(g, b))
                val mn = min(r, min(g, b))
                val sat = if (mx == 0f) 0f else (mx - mn) / mx
                val score = sat * (0.4f + 0.6f * mx)
                if (sat > 0.28f && mx > 0.22f && score > bestScore) {
                    bestScore = score
                    bestColor = Color(r, g, b, 1f)
                }
            }
        }
        bmp.recycle()
        bestColor
    }.getOrNull()
}
