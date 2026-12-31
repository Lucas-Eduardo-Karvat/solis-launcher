package com.lucas.solis.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lucas.solis.core.model.WallpaperStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val CUSTOM_WALLPAPER_FILENAME = "custom_wallpaper.webp"

@DrawableRes
private fun WallpaperStyle.toWallpaperDrawableRes(): Int? = when (this) {
    WallpaperStyle.SOLIS_HORIZON -> R.drawable.wp_solis_horizon
    WallpaperStyle.NATURE_FOREST -> R.drawable.wp_nordic_pine
    WallpaperStyle.WEBB_COSMOS -> R.drawable.wp_webb_carina
    WallpaperStyle.WEBB_PILLARS -> R.drawable.wp_webb_pillars
    WallpaperStyle.GREEN_MEADOW -> R.drawable.wp_green_meadow
    WallpaperStyle.CALM_OCEAN -> R.drawable.wp_calm_ocean
    WallpaperStyle.CONCRETE_ARCH -> R.drawable.wp_concrete_arch
    WallpaperStyle.MINIMAL_AMOLED -> R.drawable.wp_obsidian_dune
    WallpaperStyle.ALABASTER_PAPER -> R.drawable.wp_alabaster_ceramic
    WallpaperStyle.COLORFUL_AURORA -> R.drawable.wp_prism_glass
    WallpaperStyle.CARTOON_SKY -> R.drawable.wp_wanderlust_valley
    WallpaperStyle.SOPHISTICATED_NOIR -> R.drawable.wp_atelier_noir
    WallpaperStyle.CUSTOM_GALLERY -> null
    WallpaperStyle.SYSTEM_WALLPAPER -> null
}

private fun WallpaperStyle.fallbackBaseColor(): Color = when (this) {
    WallpaperStyle.SOLIS_HORIZON -> Color(0xFF111626)
    WallpaperStyle.NATURE_FOREST -> Color(0xFF10201B)
    WallpaperStyle.WEBB_COSMOS -> Color(0xFF0A1220)
    WallpaperStyle.WEBB_PILLARS -> Color(0xFF0C1018)
    WallpaperStyle.GREEN_MEADOW -> Color(0xFF10241A)
    WallpaperStyle.CALM_OCEAN -> Color(0xFF15192B)
    WallpaperStyle.CONCRETE_ARCH -> Color(0xFF181B20)
    WallpaperStyle.MINIMAL_AMOLED -> Color(0xFF070709)
    WallpaperStyle.ALABASTER_PAPER -> Color(0xFFF3EFE6)
    WallpaperStyle.COLORFUL_AURORA -> Color(0xFF130E24)
    WallpaperStyle.CARTOON_SKY -> Color(0xFF1D1528)
    WallpaperStyle.SOPHISTICATED_NOIR -> Color(0xFF0F1117)
    WallpaperStyle.CUSTOM_GALLERY -> Color(0xFF121620)
    WallpaperStyle.SYSTEM_WALLPAPER -> Color.Transparent
}

/**
 * Memory-efficient off-main-thread wallpaper decoder using RGB_565 (50% less RAM than ARGB_8888)
 * and 1/4-scale downsampling (`inSampleSize = 4`, ~324 KB) for Solis Studio previews.
 */
private object WallpaperBitmapCache {
    private val fullCache = LruCache<Int, ImageBitmap>(2)
    private val previewCache = LruCache<Int, ImageBitmap>(18)

    @Volatile
    private var customFull: Pair<Int, ImageBitmap>? = null

    @Volatile
    private var customPreview: Pair<Int, ImageBitmap>? = null

    fun clearCustom() {
        customFull = null
        customPreview = null
    }

    fun peekFull(@DrawableRes resId: Int): ImageBitmap? = fullCache.get(resId)

    fun peekPreview(@DrawableRes resId: Int): ImageBitmap? = previewCache.get(resId)

    fun peekCustomFull(version: Int): ImageBitmap? = customFull?.takeIf { it.first == version }?.second

    fun peekCustomPreview(version: Int): ImageBitmap? = customPreview?.takeIf { it.first == version }?.second

    suspend fun loadFull(context: Context, @DrawableRes resId: Int): ImageBitmap? {
        fullCache.get(resId)?.let { return it }
        return withContext(Dispatchers.IO) {
            fullCache.get(resId)?.let { return@withContext it }
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)
                ?.asImageBitmap()
                ?.also { fullCache.put(resId, it) }
        }
    }

    suspend fun loadPreview(context: Context, @DrawableRes resId: Int): ImageBitmap? {
        previewCache.get(resId)?.let { return it }
        return withContext(Dispatchers.IO) {
            previewCache.get(resId)?.let { return@withContext it }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 4
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, resId, opts)
                ?.asImageBitmap()
                ?.also { previewCache.put(resId, it) }
        }
    }

    suspend fun loadCustomFull(context: Context, version: Int): ImageBitmap? {
        peekCustomFull(version)?.let { return it }
        return withContext(Dispatchers.IO) {
            val file = File(context.filesDir, CUSTOM_WALLPAPER_FILENAME)
            if (!file.exists()) return@withContext null
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
                ?.asImageBitmap()
                ?.also { customFull = version to it }
        }
    }

    suspend fun loadCustomPreview(context: Context, version: Int): ImageBitmap? {
        peekCustomPreview(version)?.let { return it }
        return withContext(Dispatchers.IO) {
            val file = File(context.filesDir, CUSTOM_WALLPAPER_FILENAME)
            if (!file.exists()) return@withContext null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 4
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
                ?.asImageBitmap()
                ?.also { customPreview = version to it }
        }
    }
}

/**
 * Copies and optimizes a user-selected gallery photo into app-internal storage as a WebP
 * wallpaper (`<= 1080x2400`) so it persists reliably without temporary URI permissions.
 */
suspend fun importCustomWallpaperFromUri(
    context: Context,
    uri: Uri,
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching false

        var sample = 1
        while ((bounds.outWidth / sample) > 2160 || (bounds.outHeight / sample) > 4800) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: return@runCatching false

        val maxW = 1080
        val maxH = 2400
        val scale = min(1f, min(maxW.toFloat() / decoded.width, maxH.toFloat() / decoded.height))
        val targetW = max(1, (decoded.width * scale).roundToInt())
        val targetH = max(1, (decoded.height * scale).roundToInt())
        val finalBmp = if (scale < 0.99f) {
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val outFile = File(context.filesDir, CUSTOM_WALLPAPER_FILENAME)
        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }
        FileOutputStream(outFile).use { fos ->
            finalBmp.compress(format, 86, fos)
        }
        finalBmp.recycle()
        WallpaperBitmapCache.clearCustom()
        true
    }.getOrDefault(false)
}

/**
 * Full-bleed high-resolution wallpaper renderer (`1080x2400` WebP decoded off-thread as RGB_565)
 * with memoized legibility gradient scrims.
 */
@Composable
fun SolisWallpaperBackground(
    wallpaperStyle: WallpaperStyle,
    customWallpaperVersion: Int = 0,
    modifier: Modifier = Modifier,
) {
    if (wallpaperStyle == WallpaperStyle.SYSTEM_WALLPAPER) {
        val systemScrim = remember {
            Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.22f),
                    Color.Black.copy(alpha = 0.12f),
                    Color.Black.copy(alpha = 0.28f),
                ),
            )
        }
        Box(modifier = modifier.background(systemScrim))
        return
    }

    val context = LocalContext.current
    val isCustom = wallpaperStyle == WallpaperStyle.CUSTOM_GALLERY
    val drawableRes = wallpaperStyle.toWallpaperDrawableRes()

    var bitmap by remember(drawableRes, isCustom, customWallpaperVersion) {
        mutableStateOf(
            when {
                isCustom -> WallpaperBitmapCache.peekCustomFull(customWallpaperVersion)
                drawableRes != null -> WallpaperBitmapCache.peekFull(drawableRes)
                else -> null
            },
        )
    }
    if (bitmap == null) {
        LaunchedEffect(drawableRes, isCustom, customWallpaperVersion) {
            bitmap = when {
                isCustom -> WallpaperBitmapCache.loadCustomFull(context, customWallpaperVersion)
                drawableRes != null -> WallpaperBitmapCache.loadFull(context, drawableRes)
                else -> null
            }
        }
    }

    val scrimBrush = remember(wallpaperStyle) {
        when (wallpaperStyle) {
            WallpaperStyle.ALABASTER_PAPER -> Brush.verticalGradient(
                colors = listOf(
                    Color(0x28F6F4EE),
                    Color(0x14F6F4EE),
                    Color(0x18F6F4EE),
                ),
            )

            WallpaperStyle.MINIMAL_AMOLED -> Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.14f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.12f),
                ),
            )

            else -> Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.28f),
                    Color.Black.copy(alpha = 0.16f),
                    Color.Black.copy(alpha = 0.34f),
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaperStyle.fallbackBaseColor()),
    ) {
        val currentBitmap = bitmap
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBrush),
        )
    }
}

/**
 * Renders a lightweight downsampled preview (`270×600` RGB_565, ~324 KB) of any [WallpaperStyle]
 * inside Solis Studio phone mockups and thumbnails.
 */
@Composable
fun WallpaperMiniPreview(
    wallpaperStyle: WallpaperStyle,
    customWallpaperVersion: Int = 0,
    modifier: Modifier = Modifier,
) {
    if (wallpaperStyle == WallpaperStyle.SYSTEM_WALLPAPER) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1D283A),
                        Color(0xFF2E3C54),
                        Color(0xFF111827),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x4560A5FA), Color.Transparent),
                    center = Offset(w * 0.25f, h * 0.30f),
                    radius = min(w, h) * 0.7f,
                ),
                radius = min(w, h) * 0.7f,
                center = Offset(w * 0.25f, h * 0.30f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x38FBBF24), Color.Transparent),
                    center = Offset(w * 0.80f, h * 0.72f),
                    radius = min(w, h) * 0.65f,
                ),
                radius = min(w, h) * 0.65f,
                center = Offset(w * 0.80f, h * 0.72f),
            )
        }
        return
    }

    val context = LocalContext.current
    val isCustom = wallpaperStyle == WallpaperStyle.CUSTOM_GALLERY
    val drawableRes = wallpaperStyle.toWallpaperDrawableRes()

    var previewBitmap by remember(drawableRes, isCustom, customWallpaperVersion) {
        mutableStateOf(
            when {
                isCustom -> WallpaperBitmapCache.peekCustomPreview(customWallpaperVersion)
                drawableRes != null -> WallpaperBitmapCache.peekPreview(drawableRes)
                else -> null
            },
        )
    }
    if (previewBitmap == null) {
        LaunchedEffect(drawableRes, isCustom, customWallpaperVersion) {
            previewBitmap = when {
                isCustom -> WallpaperBitmapCache.loadCustomPreview(context, customWallpaperVersion)
                drawableRes != null -> WallpaperBitmapCache.loadPreview(context, drawableRes)
                else -> null
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaperStyle.fallbackBaseColor()),
        contentAlignment = Alignment.Center,
    ) {
        val bmp = previewBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (isCustom) {
            Icon(
                imageVector = Icons.Rounded.PhotoLibrary,
                contentDescription = "Escolher da galeria",
                tint = Color(0xFFFFB84D),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
