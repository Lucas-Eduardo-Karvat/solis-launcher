package com.lucas.solis.core.ui

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.lucas.solis.core.model.IconVisualStyle
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private val PastelAccentPalette = listOf(
    Color(0xFFFF7597),
    Color(0xFF5EEAD4),
    Color(0xFFFBBF24),
    Color(0xFFC084FC),
    Color(0xFF60A5FA),
    Color(0xFF34D399),
    Color(0xFFFB923C),
)

private val StickerAccentPalette = listOf(
    Color(0xFFE05A47),
    Color(0xFF2A9D8F),
    Color(0xFFE76F51),
    Color(0xFF3B82F6),
    Color(0xFF8B5CF6),
    Color(0xFFD97706),
    Color(0xFFEC4899),
)

/**
 * Samples a vibrant dominant accent color from an Android [Drawable], falling back to a
 * deterministic palette color when the icon is monochrome or unavailable.
 */
private fun extractVibrantAccent(drawable: Drawable?, packageKey: String, palette: List<Color>): Color {
    if (drawable != null) {
        val sampled = runCatching {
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
            bestColor
        }.getOrNull()
        if (sampled != null) return sampled
    }
    val idx = abs(packageKey.hashCode()) % palette.size
    return palette[idx]
}

/**
 * Renders a raw Android [Drawable] inside Jetpack Compose with memoized bitmap conversion.
 */
@Composable
fun AppIconImage(
    drawable: Drawable?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
) {
    if (drawable == null) return
    val bitmap = remember(drawable) {
        drawable.toBitmap(width = 128, height = 128).asImageBitmap()
    }
    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        colorFilter = colorFilter,
    )
}

/**
 * Renders an app icon styled with Niagara Anycons-inspired visual treatments powered by
 * open-source Lawnicons vector drawables ([LawniconsCatalog]).
 */
@Composable
fun StyledAppIcon(
    drawable: Drawable?,
    @DrawableRes fallbackVectorRes: Int? = null,
    contentDescription: String?,
    iconStyle: IconVisualStyle,
    sizeDp: Int,
    packageKey: String = "",
    label: String = "",
    modifier: Modifier = Modifier,
) {
    if (iconStyle == IconVisualStyle.HIDDEN) return

    val palette = LocalSolisPalette.current
    val iconSize = sizeDp.dp
    val lawnVectorRes = remember(packageKey, label, fallbackVectorRes) {
        fallbackVectorRes ?: LawniconsCatalog.resolve(packageKey, label)
    }

    when (iconStyle) {
        IconVisualStyle.LAWN_LINE -> {
            // Pure borderless vector line icon floating directly over the wallpaper (Niagara Outlined style)
            val tintColor = palette.iconLineTint
            val glyphSize = (sizeDp * 0.78f).dp
            Box(
                modifier = modifier.size(iconSize),
                contentAlignment = Alignment.Center,
            ) {
                if (palette.useTextShadow) {
                    Image(
                        painter = painterResource(id = lawnVectorRes),
                        contentDescription = null,
                        modifier = Modifier
                            .size(glyphSize)
                            .offset(y = 1.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.34f), BlendMode.SrcIn),
                    )
                }
                Image(
                    painter = painterResource(id = lawnVectorRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.size(glyphSize),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(tintColor, BlendMode.SrcIn),
                )
            }
        }

        IconVisualStyle.NIAGARA_DOTS -> {
            // Niagara Launcher signature distraction-free Minimal Dots
            val dotColor = remember(drawable, packageKey) {
                extractVibrantAccent(drawable, packageKey, PastelAccentPalette)
            }
            val dotDiameter = (sizeDp * 0.30f).coerceIn(7f, 13f).dp
            val haloDiameter = (sizeDp * 0.52f).coerceIn(13f, 22f).dp
            Box(
                modifier = modifier
                    .width((sizeDp * 0.65f).dp)
                    .height(iconSize),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(haloDiameter)
                        .clip(CircleShape)
                        .background(dotColor.copy(alpha = 0.24f)),
                )
                Box(
                    modifier = Modifier
                        .size(dotDiameter)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
        }

        IconVisualStyle.SOFT_STICKER -> {
            // Niagara Sticker: clean die-cut soft ivory sticker with vibrant tinted vector glyph
            val accentColor = remember(drawable, packageKey) {
                extractVibrantAccent(drawable, packageKey, StickerAccentPalette)
            }
            val shape = RoundedCornerShape(percent = 36)
            val pad = (sizeDp * 0.19f).dp.coerceAtLeast(3.dp)
            Box(modifier = modifier.size(iconSize)) {
                // Soft subtle drop shadow
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = 1.5.dp)
                        .clip(shape)
                        .background(Color.Black.copy(alpha = 0.22f)),
                )
                // Clean soft cream/white die-cut sticker card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(Color(0xFFFFFDF8))
                        .border(0.75.dp, Color.Black.copy(alpha = 0.08f), shape)
                        .padding(pad),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = lawnVectorRes),
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(accentColor, BlendMode.SrcIn),
                    )
                }
            }
        }

        IconVisualStyle.PASTEL_TONAL -> {
            // Borderless Material You soft tonal capsule with matching pastel vector glyph
            val pastelColor = remember(packageKey) {
                val idx = abs(packageKey.hashCode()) % PastelAccentPalette.size
                PastelAccentPalette[idx]
            }
            val shape = RoundedCornerShape(percent = 35)
            val pad = (sizeDp * 0.20f).dp.coerceAtLeast(3.dp)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(pastelColor.copy(alpha = 0.20f))
                    .padding(pad),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = lawnVectorRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(pastelColor, BlendMode.SrcIn),
                )
            }
        }

        IconVisualStyle.FROSTED_GLASS -> {
            // Translucent frosted squircle with ultra-fine specular edge + crisp Lawnicons vector glyph
            val shape = RoundedCornerShape(percent = 32)
            val pad = (sizeDp * 0.20f).dp.coerceAtLeast(3.dp)
            val glassTint = if (palette.useDarkText) Color.Black.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.12f)
            val edgeStart = if (palette.useDarkText) Color.Black.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.36f)
            val edgeEnd = if (palette.useDarkText) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f)

            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(glassTint)
                    .border(
                        width = 0.8.dp,
                        brush = Brush.linearGradient(colors = listOf(edgeStart, edgeEnd)),
                        shape = shape,
                    )
                    .padding(pad),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = lawnVectorRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(palette.iconLineTint, BlendMode.SrcIn),
                )
            }
        }

        IconVisualStyle.ORIGINAL -> {
            Box(modifier = modifier.size(iconSize), contentAlignment = Alignment.Center) {
                if (drawable != null) {
                    AppIconImage(
                        drawable = drawable,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = lawnVectorRes),
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }

        IconVisualStyle.HIDDEN -> Unit
    }
}
