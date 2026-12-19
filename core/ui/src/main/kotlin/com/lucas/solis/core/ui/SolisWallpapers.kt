package com.lucas.solis.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.lucas.solis.core.model.WallpaperStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

@DrawableRes
private fun WallpaperStyle.toWallpaperDrawableRes(): Int? = when (this) {
    WallpaperStyle.SOLIS_HORIZON -> R.drawable.wp_solis_horizon
    WallpaperStyle.NATURE_FOREST -> R.drawable.wp_nordic_pine
    WallpaperStyle.MINIMAL_AMOLED -> R.drawable.wp_obsidian_dune
    WallpaperStyle.ALABASTER_PAPER -> R.drawable.wp_alabaster_ceramic
    WallpaperStyle.COLORFUL_AURORA -> R.drawable.wp_prism_glass
    WallpaperStyle.CARTOON_SKY -> R.drawable.wp_wanderlust_valley
    WallpaperStyle.SOPHISTICATED_NOIR -> R.drawable.wp_atelier_noir
    WallpaperStyle.SYSTEM_WALLPAPER -> null
}

private fun WallpaperStyle.fallbackBaseColor(): Color = when (this) {
    WallpaperStyle.SOLIS_HORIZON -> Color(0xFF111626)
    WallpaperStyle.NATURE_FOREST -> Color(0xFF10201B)
    WallpaperStyle.MINIMAL_AMOLED -> Color(0xFF070709)
    WallpaperStyle.ALABASTER_PAPER -> Color(0xFFF3EFE6)
    WallpaperStyle.COLORFUL_AURORA -> Color(0xFF130E24)
    WallpaperStyle.CARTOON_SKY -> Color(0xFF1D1528)
    WallpaperStyle.SOPHISTICATED_NOIR -> Color(0xFF0F1117)
    WallpaperStyle.SYSTEM_WALLPAPER -> Color.Transparent
}

/**
 * Memory-efficient off-main-thread wallpaper decoder using RGB_565 (50% less RAM than ARGB_8888)
 * and 1/4-scale downsampling (`inSampleSize = 4`, ~324 KB vs 10.4 MB) for Solis Studio previews.
 */
private object WallpaperBitmapCache {
    // Full-screen cache: holds up to 2 active full-res RGB_565 wallpapers (~10.4 MB max)
    private val fullCache = LruCache<Int, ImageBitmap>(2)

    // Preview cache: holds all 7 downsampled 270×600 RGB_565 thumbnails (~2.3 MB total!)
    private val previewCache = LruCache<Int, ImageBitmap>(8)

    fun peekFull(@DrawableRes resId: Int): ImageBitmap? = fullCache.get(resId)

    fun peekPreview(@DrawableRes resId: Int): ImageBitmap? = previewCache.get(resId)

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
}

/**
 * Full-bleed high-resolution wallpaper renderer (`1080x2400` WebP decoded off-thread as RGB_565)
 * with memoized legibility gradient scrims.
 */
@Composable
fun SolisWallpaperBackground(
    wallpaperStyle: WallpaperStyle,
    modifier: Modifier = Modifier,
) {
    val drawableRes = wallpaperStyle.toWallpaperDrawableRes()
    if (drawableRes == null) {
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
    var bitmap by remember(drawableRes) {
        mutableStateOf(WallpaperBitmapCache.peekFull(drawableRes))
    }
    if (bitmap == null) {
        LaunchedEffect(drawableRes) {
            bitmap = WallpaperBitmapCache.loadFull(context, drawableRes)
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
 * inside Solis Studio phone mockups and thumbnails without ever decoding 10MB full-res bitmaps
 * on the main thread.
 */
@Composable
fun WallpaperMiniPreview(
    wallpaperStyle: WallpaperStyle,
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

    val drawableRes = wallpaperStyle.toWallpaperDrawableRes() ?: return
    val context = LocalContext.current
    var previewBitmap by remember(drawableRes) {
        mutableStateOf(WallpaperBitmapCache.peekPreview(drawableRes))
    }
    if (previewBitmap == null) {
        LaunchedEffect(drawableRes) {
            previewBitmap = WallpaperBitmapCache.loadPreview(context, drawableRes)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaperStyle.fallbackBaseColor()),
    ) {
        val bmp = previewBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
