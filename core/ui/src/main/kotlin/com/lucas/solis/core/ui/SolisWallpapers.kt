package com.lucas.solis.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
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
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-bleed art-directed vector & shader wallpaper renderer for Solis Launcher styles.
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
                            Color.Black.copy(alpha = 0.10f),
                            Color.Black.copy(alpha = 0.26f),
                        ),
                    ),
                ),
            )
        }

        WallpaperStyle.SOLIS_HORIZON -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawSolisHorizonWallpaper()
            }
        }

        WallpaperStyle.NATURE_FOREST -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawNordicPineWallpaper()
            }
        }

        WallpaperStyle.MINIMAL_AMOLED -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawObsidianMonoWallpaper()
            }
        }

        WallpaperStyle.ALABASTER_PAPER -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawAlabasterPaperWallpaper()
            }
        }

        WallpaperStyle.COLORFUL_AURORA -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawPrismSilkWallpaper()
            }
        }

        WallpaperStyle.CARTOON_SKY -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawPopBrutalWallpaper()
            }
        }

        WallpaperStyle.SOPHISTICATED_NOIR -> {
            Canvas(modifier = modifier.fillMaxSize()) {
                drawAtelierNoirWallpaper()
            }
        }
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
            // Soft atmospheric abstract wave hint representing user's OS wallpaper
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

/**
 * Signature Solis theme: Deep indigo dusk sky descending into a golden solar eclipse horizon.
 */
private fun DrawScope.drawSolisHorizonWallpaper() {
    val w = size.width
    val h = size.height

    // Deep atmospheric twilight gradient
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF060914),
                0.35f to Color(0xFF111833),
                0.62f to Color(0xFF2B1D42),
                0.78f to Color(0xFF632A43),
                1.00f to Color(0xFF06080E),
            ),
        ),
    )

    // Golden-amber atmospheric solar corona rising behind the horizon curve
    val coronaCenter = Offset(w * 0.50f, h * 0.76f)
    val coronaRadius = min(w, h) * 0.82f
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xBBFDE68A),
                0.28f to Color(0x80F59E0B),
                0.60f to Color(0x28D97706),
                1.00f to Color.Transparent,
            ),
            center = coronaCenter,
            radius = coronaRadius,
        ),
        radius = coronaRadius,
        center = coronaCenter,
    )

    // Sleek dark planetary/horizon silhouette covering the bottom 25%
    val horizonPath = Path().apply {
        moveTo(-w * 0.10f, h * 0.80f)
        quadraticTo(w * 0.50f, h * 0.69f, w * 1.10f, h * 0.80f)
        lineTo(w * 1.10f, h * 1.05f)
        lineTo(-w * 0.10f, h * 1.05f)
        close()
    }
    drawPath(path = horizonPath, color = Color(0xFF06080E))

    // Delicate glowing solar rim highlight along the horizon arc
    val rimPath = Path().apply {
        moveTo(0f, h * 0.79f)
        quadraticTo(w * 0.50f, h * 0.69f, w, h * 0.79f)
    }
    drawPath(
        path = rimPath,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0x88F59E0B),
                Color(0xEEFEF08A),
                Color(0x88F59E0B),
                Color.Transparent,
            ),
        ),
        style = Stroke(width = (min(w, h) * 0.004f).coerceIn(1.5f, 3.5f), cap = StrokeCap.Round),
    )
}

/**
 * Nordic Pine: Atmospheric misty Scandinavian mountain valley at dawn.
 */
private fun DrawScope.drawNordicPineWallpaper() {
    val w = size.width
    val h = size.height

    // Smooth atmospheric misty dawn sky
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF10201D),
                0.34f to Color(0xFF1E3732),
                0.60f to Color(0xFF3A5D54),
                0.76f to Color(0xFF66887D),
                1.00f to Color(0xFF0A1613),
            ),
        ),
    )

    // Diffused pale morning sun glow veiled in alpine mist
    val sunCenter = Offset(w * 0.72f, h * 0.25f)
    val sunR = min(w, h) * 0.095f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x55F3D790),
                Color(0x22E9C46A),
                Color.Transparent,
            ),
            center = sunCenter,
            radius = sunR * 4.5f,
        ),
        radius = sunR * 4.5f,
        center = sunCenter,
    )
    drawCircle(
        color = Color(0x99F6E2A8),
        radius = sunR,
        center = sunCenter,
    )

    // Layer 1: Distant misty alpine peak
    val ridge1 = Path().apply {
        moveTo(0f, h * 0.62f)
        cubicTo(w * 0.24f, h * 0.52f, w * 0.45f, h * 0.64f, w * 0.72f, h * 0.54f)
        cubicTo(w * 0.88f, h * 0.49f, w * 0.95f, h * 0.56f, w, h * 0.59f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(ridge1, color = Color(0xFF32534A))

    // Soft valley mist veil 1
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0x22DCEAE4), Color.Transparent),
            startY = h * 0.56f,
            endY = h * 0.74f,
        ),
    )

    // Layer 2: Mid spruce ridge
    val ridge2 = Path().apply {
        moveTo(0f, h * 0.72f)
        cubicTo(w * 0.28f, h * 0.65f, w * 0.54f, h * 0.76f, w * 0.80f, h * 0.67f)
        cubicTo(w * 0.92f, h * 0.63f, w * 0.96f, h * 0.68f, w, h * 0.70f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(ridge2, color = Color(0xFF1F3932))

    // Soft valley mist veil 2
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0x18CBE0D7), Color.Transparent),
            startY = h * 0.68f,
            endY = h * 0.84f,
        ),
    )

    // Layer 3: Deep pine slope
    val ridge3 = Path().apply {
        moveTo(0f, h * 0.81f)
        cubicTo(w * 0.30f, h * 0.76f, w * 0.62f, h * 0.86f, w, h * 0.78f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(ridge3, color = Color(0xFF122520))

    // Layer 4: Foreground dark forest base
    val ridge4 = Path().apply {
        moveTo(0f, h * 0.90f)
        cubicTo(w * 0.36f, h * 0.86f, w * 0.68f, h * 0.94f, w, h * 0.88f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(ridge4, color = Color(0xFF081310))
}

/**
 * Obsidian Mono: Pure OLED black canvas with subtle Nothing-OS-inspired radial dot matrix.
 */
private fun DrawScope.drawObsidianMonoWallpaper() {
    val w = size.width
    val h = size.height

    drawRect(color = Color.Black)

    val spacing = (min(w, h) * 0.055f).coerceIn(14f, 34f)
    val dotR = (spacing * 0.085f).coerceIn(1.2f, 2.6f)
    val origin = Offset(w * 0.88f, h * 0.16f)
    val maxDist = min(w, h) * 0.72f

    var y = spacing * 0.5f
    while (y < h * 0.65f) {
        var x = w * 0.25f
        while (x < w) {
            val dist = hypot(x - origin.x, y - origin.y)
            if (dist < maxDist) {
                val factor = (1f - dist / maxDist)
                val alpha = 0.14f * factor * factor
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = dotR,
                    center = Offset(x, y),
                )
            }
            x += spacing
        }
        y += spacing
    }

    // Single ultra-fine architectural rule
    drawLine(
        color = Color.White.copy(alpha = 0.06f),
        start = Offset(w * 0.08f, h * 0.86f),
        end = Offset(w * 0.92f, h * 0.86f),
        strokeWidth = 1f,
    )
}

/**
 * Alabaster Paper: Crisp matte off-white editorial E-Ink paper with minimalist registration marks.
 */
private fun DrawScope.drawAlabasterPaperWallpaper() {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF6F4EE),
                Color(0xFFF1EEE6),
                Color(0xFFEAE6DC),
            ),
        ),
    )

    // Subtle architectural registration circle & hairline rule
    val inkSubtle = Color(0x10141414)
    val center = Offset(w * 0.84f, h * 0.18f)
    val r = min(w, h) * 0.30f
    drawCircle(color = inkSubtle, radius = r, center = center, style = Stroke(width = 1.2f))
    drawCircle(color = Color(0x0A141414), radius = r * 1.45f, center = center, style = Stroke(width = 1.0f))

    drawLine(
        color = Color(0x0C141414),
        start = Offset(w * 0.06f, h * 0.08f),
        end = Offset(w * 0.06f, h * 0.92f),
        strokeWidth = 1f,
    )
}

/**
 * Prism Silk: Smooth modern silk-wave chromatic aurora with dark glass legibility veil.
 */
private fun DrawScope.drawPrismSilkWallpaper() {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A0818),
                Color(0xFF140D2B),
                Color(0xFF090714),
            ),
        ),
    )

    // Soft overlapping chromatic mesh glows
    val glows = listOf(
        Triple(Offset(w * 0.15f, h * 0.22f), min(w, h) * 0.72f, Color(0x70FF477E)),
        Triple(Offset(w * 0.88f, h * 0.30f), min(w, h) * 0.78f, Color(0x66F59E0B)),
        Triple(Offset(w * 0.75f, h * 0.78f), min(w, h) * 0.76f, Color(0x6600BBF9)),
        Triple(Offset(w * 0.20f, h * 0.82f), min(w, h) * 0.74f, Color(0x707B2CBF)),
    )
    glows.forEach { (center, radius, color) ->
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

    // Translucent flowing diagonal silk ribbon
    val ribbon = Path().apply {
        moveTo(-w * 0.1f, h * 0.56f)
        cubicTo(w * 0.30f, h * 0.42f, w * 0.65f, h * 0.68f, w * 1.1f, h * 0.46f)
        lineTo(w * 1.1f, h * 0.66f)
        cubicTo(w * 0.65f, h * 0.86f, w * 0.30f, h * 0.60f, -w * 0.1f, h * 0.74f)
        close()
    }
    drawPath(
        path = ribbon,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0x38FF477E),
                Color(0x40A855F7),
                Color(0x3800BBF9),
            ),
        ),
    )

    // Dark glass veil keeping white typography effortlessly legible
    drawRect(color = Color(0x36080712))
}

/**
 * Pop Brutal: Designer Neo-Brutalist flat geometric pop-art canvas with halftone dots and crisp ink strokes.
 */
private fun DrawScope.drawPopBrutalWallpaper() {
    val w = size.width
    val h = size.height
    val ink = Color(0xFF18181B)
    val strokeW = (min(w, h) * 0.0065f).coerceIn(2f, 4.5f)

    // Warm editorial buttercream paper base
    drawRect(color = Color(0xFFFFF8EB))

    // Subtle comic halftone dot pattern in top-right and bottom-left corners
    val spacing = (min(w, h) * 0.05f).coerceIn(12f, 28f)
    val dotR = (spacing * 0.08f).coerceIn(1.2f, 2.2f)
    var y = spacing * 0.5f
    while (y < h) {
        var x = spacing * 0.5f
        while (x < w) {
            val topRightDist = hypot(x - w, y)
            val bottomLeftDist = hypot(x, y - h)
            val minCorner = min(topRightDist, bottomLeftDist)
            val threshold = min(w, h) * 0.55f
            if (minCorner < threshold) {
                val alpha = 0.09f * (1f - minCorner / threshold)
                drawCircle(color = ink.copy(alpha = alpha), radius = dotR, center = Offset(x, y))
            }
            x += spacing
        }
        y += spacing
    }

    // Top-right Bauhaus geometric pop-art sun quarter & coral pill accent
    val topArcR = min(w, h) * 0.24f
    val topCorner = Offset(w, 0f)
    drawCircle(color = Color(0xFFFFD166), radius = topArcR, center = topCorner)
    drawCircle(color = ink, radius = topArcR, center = topCorner, style = Stroke(width = strokeW))

    // Offset Neo-Brutalist coral pill badge near top-right edge
    val pillW = min(w, h) * 0.16f
    val pillH = pillW * 0.42f
    val pillPos = Offset(w * 0.74f, h * 0.17f)
    drawRoundRect(
        color = ink,
        topLeft = Offset(pillPos.x + strokeW, pillPos.y + strokeW),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
    )
    drawRoundRect(
        color = Color(0xFFFF6B6B),
        topLeft = pillPos,
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
    )
    drawRoundRect(
        color = ink,
        topLeft = pillPos,
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH / 2f, pillH / 2f),
        style = Stroke(width = strokeW),
    )

    // Bottom-right stepped geometric wave accents (mint & periwinkle) keeping center clean
    val mintWave = Path().apply {
        moveTo(w * 0.45f, h + strokeW)
        cubicTo(w * 0.56f, h * 0.87f, w * 0.82f, h * 0.90f, w + strokeW, h * 0.80f)
        lineTo(w + strokeW, h + strokeW)
        close()
    }
    drawPath(mintWave, color = Color(0xFF7FDBDA))
    drawPath(mintWave, color = ink, style = Stroke(width = strokeW))

    val lavenderWave = Path().apply {
        moveTo(w * 0.68f, h + strokeW)
        cubicTo(w * 0.78f, h * 0.92f, w * 0.92f, h * 0.94f, w + strokeW, h * 0.89f)
        lineTo(w + strokeW, h + strokeW)
        close()
    }
    drawPath(lavenderWave, color = Color(0xFFC4B5FD))
    drawPath(lavenderWave, color = ink, style = Stroke(width = strokeW))
}

/**
 * Atelier Noir: Horological satin onyx with champagne spotlight and watch-dial hairline ticks.
 */
private fun DrawScope.drawAtelierNoirWallpaper() {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF08090D),
                Color(0xFF12141C),
                Color(0xFF090A0F),
            ),
        ),
    )

    // Brushed bronze-champagne radial spotlight
    val dialCenter = Offset(w * 0.86f, h * 0.20f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x22C9A85C),
                Color(0x0DC9A85C),
                Color.Transparent,
            ),
            center = dialCenter,
            radius = min(w, h) * 0.72f,
        ),
        radius = min(w, h) * 0.72f,
        center = dialCenter,
    )

    // Horological concentric champagne dial rings & 12 precision tick marks
    val gold = Color(0x28C9A85C)
    val r1 = min(w, h) * 0.30f
    val r2 = r1 * 1.42f
    drawCircle(color = gold, radius = r1, center = dialCenter, style = Stroke(width = 1.2f))
    drawCircle(color = Color(0x18C9A85C), radius = r2, center = dialCenter, style = Stroke(width = 0.9f))

    for (i in 0 until 12) {
        val rad = Math.toRadians(i * 30.0)
        val inner = Offset(
            dialCenter.x + (r1 * 0.92f * cos(rad)).toFloat(),
            dialCenter.y + (r1 * 0.92f * sin(rad)).toFloat(),
        )
        val outer = Offset(
            dialCenter.x + (r1 * 1.00f * cos(rad)).toFloat(),
            dialCenter.y + (r1 * 1.00f * sin(rad)).toFloat(),
        )
        drawLine(color = Color(0x36C9A85C), start = inner, end = outer, strokeWidth = 1.2f)
    }

    // Bottom subtle gold curve
    drawCircle(
        color = Color(0x18C9A85C),
        radius = min(w, h) * 0.44f,
        center = Offset(w * 0.10f, h * 0.94f),
        style = Stroke(width = 1.0f),
    )
}
