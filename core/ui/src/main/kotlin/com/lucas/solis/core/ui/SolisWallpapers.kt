package com.lucas.solis.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.lucas.solis.core.model.WallpaperStyle
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-bleed vector wallpaper renderer for Solis Launcher styles.
 * For [WallpaperStyle.SYSTEM_WALLPAPER], keeps the window transparent so Android's OS wallpaper shows through.
 */
@Composable
fun SolisWallpaperBackground(
    wallpaperStyle: WallpaperStyle,
    modifier: Modifier = Modifier,
) {
    when (wallpaperStyle) {
        WallpaperStyle.SYSTEM_WALLPAPER -> {
            Box(
                modifier = modifier.background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.12f),
                            Color.Black.copy(alpha = 0.26f),
                        ),
                    ),
                ),
            )
        }

        WallpaperStyle.NATURE_FOREST -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawNatureForestWallpaper()
            }
        }

        WallpaperStyle.MINIMAL_AMOLED -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawMinimalAmoledWallpaper()
            }
        }

        WallpaperStyle.COLORFUL_AURORA -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawColorfulAuroraWallpaper()
            }
        }

        WallpaperStyle.CARTOON_SKY -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawCartoonSkyWallpaper()
            }
        }

        WallpaperStyle.SOPHISTICATED_NOIR -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawSophisticatedNoirWallpaper()
            }
        }
    }
}

/**
 * Renders a compact clipped preview of any [WallpaperStyle] (used inside Settings style cards).
 */
@Composable
fun WallpaperMiniPreview(
    wallpaperStyle: WallpaperStyle,
    modifier: Modifier = Modifier,
) {
    if (wallpaperStyle == WallpaperStyle.SYSTEM_WALLPAPER) {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1F2937),
                        Color(0xFF374151),
                        Color(0xFF111827),
                    ),
                ),
            ),
        )
    } else {
        SolisWallpaperBackground(
            wallpaperStyle = wallpaperStyle,
            modifier = modifier,
        )
    }
}

private fun DrawScope.drawNatureForestWallpaper() {
    val w = size.width
    val h = size.height

    // Twilight forest sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A1B13),
                Color(0xFF163526),
                Color(0xFF2B563B),
                Color(0xFF1A3A28),
            ),
        ),
    )

    // Warm golden solar glow nestled above the ridges
    val sunCenter = Offset(w * 0.72f, h * 0.26f)
    val sunRadius = min(w, h) * 0.12f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x70F4C95D),
                Color(0x28E9C46A),
                Color.Transparent,
            ),
            center = sunCenter,
            radius = sunRadius * 3.8f,
        ),
        radius = sunRadius * 3.8f,
        center = sunCenter,
    )
    drawCircle(
        color = Color(0xFFF6D57A),
        radius = sunRadius,
        center = sunCenter,
    )

    // Soft firefly / pollen motes
    val dots = listOf(
        Offset(w * 0.22f, h * 0.18f) to 2.8f,
        Offset(w * 0.45f, h * 0.14f) to 2.2f,
        Offset(w * 0.85f, h * 0.44f) to 3.0f,
        Offset(w * 0.16f, h * 0.48f) to 2.4f,
        Offset(w * 0.62f, h * 0.56f) to 2.6f,
    )
    dots.forEach { (pt, r) ->
        drawCircle(color = Color(0x66F4C95D), radius = r, center = pt)
    }

    // Back mountain ridge
    val ridge1 = Path().apply {
        moveTo(0f, h * 0.68f)
        cubicTo(w * 0.28f, h * 0.56f, w * 0.52f, h * 0.72f, w * 0.78f, h * 0.60f)
        cubicTo(w * 0.90f, h * 0.54f, w * 0.96f, h * 0.60f, w, h * 0.64f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(path = ridge1, color = Color(0xFF163223))

    // Mid forest ridge
    val ridge2 = Path().apply {
        moveTo(0f, h * 0.78f)
        cubicTo(w * 0.22f, h * 0.72f, w * 0.48f, h * 0.84f, w * 0.74f, h * 0.74f)
        cubicTo(w * 0.88f, h * 0.69f, w * 0.96f, h * 0.76f, w, h * 0.78f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(path = ridge2, color = Color(0xFF0E2318))

    // Foreground deep pine hill
    val ridge3 = Path().apply {
        moveTo(0f, h * 0.88f)
        cubicTo(w * 0.34f, h * 0.82f, w * 0.66f, h * 0.93f, w, h * 0.85f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(path = ridge3, color = Color(0xFF07130D))
}

private fun DrawScope.drawMinimalAmoledWallpaper() {
    val w = size.width
    val h = size.height

    // Pure AMOLED black base
    drawRect(color = Color.Black)

    // Subtle monochrome architectural rings & hairline grid
    val lineColor = Color.White.copy(alpha = 0.055f)
    val center = Offset(w * 0.82f, h * 0.22f)
    val baseR = min(w, h) * 0.24f
    listOf(1f, 1.55f, 2.2f).forEach { mult ->
        drawCircle(
            color = lineColor,
            radius = baseR * mult,
            center = center,
            style = Stroke(width = 1.2f),
        )
    }

    drawLine(
        color = lineColor,
        start = Offset(0f, h * 0.78f),
        end = Offset(w, h * 0.66f),
        strokeWidth = 1.2f,
    )
}

private fun DrawScope.drawColorfulAuroraWallpaper() {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF140C29),
                Color(0xFF1F1140),
                Color(0xFF100A21),
            ),
        ),
    )

    // Overlapping vibrant aurora orbs
    val orbs = listOf(
        Triple(Offset(w * 0.18f, h * 0.20f), min(w, h) * 0.62f, Color(0x88FF5E7E)),
        Triple(Offset(w * 0.85f, h * 0.28f), min(w, h) * 0.68f, Color(0x78FFB84D)),
        Triple(Offset(w * 0.24f, h * 0.76f), min(w, h) * 0.66f, Color(0x7800D2FF)),
        Triple(Offset(w * 0.78f, h * 0.84f), min(w, h) * 0.65f, Color(0x88845EC2)),
    )
    orbs.forEach { (center, radius, color) ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }
}

private fun DrawScope.drawCartoonSkyWallpaper() {
    val w = size.width
    val h = size.height
    val ink = Color(0xFF18181B)
    val strokeW = (min(w, h) * 0.009f).coerceIn(2.5f, 6f)

    // Playful comic daytime sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF93D8FA),
                Color(0xFFD6F1FF),
                Color(0xFFFEF3C7),
            ),
        ),
    )

    // Bold outlined cartoon sun with radiating dashes
    val sunCenter = Offset(w * 0.80f, h * 0.16f)
    val sunRadius = min(w, h) * 0.105f
    drawCircle(color = Color(0xFFFACC15), radius = sunRadius, center = sunCenter)
    drawCircle(color = ink, radius = sunRadius, center = sunCenter, style = Stroke(width = strokeW))

    for (i in 0 until 8) {
        val angle = Math.toRadians(i * 45.0)
        val start = Offset(
            sunCenter.x + (sunRadius * 1.28f * cos(angle)).toFloat(),
            sunCenter.y + (sunRadius * 1.28f * sin(angle)).toFloat(),
        )
        val end = Offset(
            sunCenter.x + (sunRadius * 1.65f * cos(angle)).toFloat(),
            sunCenter.y + (sunRadius * 1.65f * sin(angle)).toFloat(),
        )
        drawLine(color = ink, start = start, end = end, strokeWidth = strokeW, cap = StrokeCap.Round)
    }

    // Puffy cartoon clouds with comic outlines
    drawCartoonCloud(Offset(w * 0.24f, h * 0.24f), min(w, h) * 0.07f, ink, strokeW)
    drawCartoonCloud(Offset(w * 0.72f, h * 0.44f), min(w, h) * 0.055f, ink, strokeW)

    // Rolling cartoon hills with bold ink borders
    val backHill = Path().apply {
        moveTo(-strokeW, h * 0.80f)
        cubicTo(w * 0.30f, h * 0.72f, w * 0.65f, h * 0.86f, w + strokeW, h * 0.76f)
        lineTo(w + strokeW, h + strokeW)
        lineTo(-strokeW, h + strokeW)
        close()
    }
    drawPath(backHill, color = Color(0xFF86EFAC))
    drawPath(backHill, color = ink, style = Stroke(width = strokeW))

    val frontHill = Path().apply {
        moveTo(-strokeW, h * 0.89f)
        cubicTo(w * 0.38f, h * 0.84f, w * 0.62f, h * 0.94f, w + strokeW, h * 0.87f)
        lineTo(w + strokeW, h + strokeW)
        lineTo(-strokeW, h + strokeW)
        close()
    }
    drawPath(frontHill, color = Color(0xFF4ADE80))
    drawPath(frontHill, color = ink, style = Stroke(width = strokeW))
}

private fun DrawScope.drawCartoonCloud(
    center: Offset,
    r: Float,
    ink: Color,
    strokeW: Float,
) {
    val puffs = listOf(
        Offset(center.x - r * 1.0f, center.y + r * 0.22f) to r * 0.75f,
        Offset(center.x, center.y - r * 0.15f) to r * 0.95f,
        Offset(center.x + r * 1.05f, center.y + r * 0.20f) to r * 0.78f,
    )
    // Outline layer first, then white fill so puffs merge cleanly
    puffs.forEach { (pt, rad) ->
        drawCircle(color = ink, radius = rad + strokeW, center = pt)
    }
    drawRoundRect(
        color = ink,
        topLeft = Offset(center.x - r * 1.35f - strokeW, center.y + r * 0.15f),
        size = Size(r * 2.75f + strokeW * 2, r * 0.85f + strokeW),
    )
    puffs.forEach { (pt, rad) ->
        drawCircle(color = Color(0xFFFFFDF7), radius = rad, center = pt)
    }
    drawRect(
        color = Color(0xFFFFFDF7),
        topLeft = Offset(center.x - r * 1.25f, center.y + r * 0.18f),
        size = Size(r * 2.55f, r * 0.78f),
    )
}

private fun DrawScope.drawSophisticatedNoirWallpaper() {
    val w = size.width
    val h = size.height

    // Satin midnight/charcoal gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0B0D12),
                Color(0xFF151822),
                Color(0xFF0D0F16),
            ),
        ),
    )

    // Subtle warm champagne ambient vignette
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x1FD4AF37),
                Color.Transparent,
            ),
            center = Offset(w * 0.78f, h * 0.18f),
            radius = min(w, h) * 0.75f,
        ),
        radius = min(w, h) * 0.75f,
        center = Offset(w * 0.78f, h * 0.18f),
    )

    // Delicate editorial champagne celestial arcs
    val gold = Color(0x28D4AF37)
    val arcCenter = Offset(w * 0.85f, h * 0.22f)
    val r1 = min(w, h) * 0.36f
    drawCircle(color = gold, radius = r1, center = arcCenter, style = Stroke(width = 1.4f))
    drawCircle(color = Color(0x1AD4AF37), radius = r1 * 1.48f, center = arcCenter, style = Stroke(width = 1.0f))

    val bottomArcCenter = Offset(w * 0.12f, h * 0.90f)
    drawCircle(color = Color(0x1FD4AF37), radius = min(w, h) * 0.42f, center = bottomArcCenter, style = Stroke(width = 1.2f))
}
