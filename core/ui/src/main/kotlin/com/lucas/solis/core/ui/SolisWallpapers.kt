package com.lucas.solis.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.lucas.solis.core.model.WallpaperStyle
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

/**
 * Full-bleed high-resolution wallpaper renderer (`1080x2400` WebP) with calibrated legibility
 * gradient scrims so typography and borderless vector line icons remain effortless to read.
 */
@Composable
fun SolisWallpaperBackground(
    wallpaperStyle: WallpaperStyle,
    modifier: Modifier = Modifier,
) {
    val drawableRes = wallpaperStyle.toWallpaperDrawableRes()
    if (drawableRes == null) {
        // SYSTEM_WALLPAPER: keep window transparent so Android's real OS wallpaper shines through
        Box(
            modifier = modifier.background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.22f),
                        Color.Black.copy(alpha = 0.12f),
                        Color.Black.copy(alpha = 0.28f),
                    ),
                ),
            ),
        )
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle calibrated legibility scrim tailored to light vs. dark photographic/editorial art
        val scrimBrush = when (wallpaperStyle) {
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBrush),
        )
    }
}

/**
 * Renders a clipped preview of any [WallpaperStyle] inside Solis Studio phone mockups and thumbnails.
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
    } else {
        SolisWallpaperBackground(
            wallpaperStyle = wallpaperStyle,
            modifier = modifier,
        )
    }
}
