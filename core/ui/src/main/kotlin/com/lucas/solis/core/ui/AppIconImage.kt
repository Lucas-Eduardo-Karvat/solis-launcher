package com.lucas.solis.core.ui

import android.graphics.Bitmap
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.lucas.solis.core.model.IconVisualStyle
import kotlin.math.abs

private val PastelNeonColors = listOf(
    Color(0xFFFF7597),
    Color(0xFF5EEAD4),
    Color(0xFFFBBF24),
    Color(0xFFC084FC),
    Color(0xFF60A5FA),
    Color(0xFFFB7185),
)

private val NeoBrutalKeycapFills = listOf(
    Color(0xFFFFE66D),
    Color(0xFFA8E6CF),
    Color(0xFFFFD3B6),
    Color(0xFFDCEEFF),
    Color(0xFFFFAAA5),
    Color(0xFFD8CCFF),
)

@Immutable
private data class ExtractedIconBitmaps(
    val fullColor: ImageBitmap,
    val monochromeGlyph: ImageBitmap?,
)

private fun extractIconBitmaps(drawable: Drawable): ExtractedIconBitmaps {
    val full = drawable.toBitmap(width = 144, height = 144).asImageBitmap()
    val mono: ImageBitmap? = if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        drawable is AdaptiveIconDrawable
    ) {
        runCatching {
            drawable.monochrome?.mutate()?.let { monoDrawable ->
                // Adaptive monochrome icons have an 18% outer mask margin (18/108 on each side).
                // Render at 160x160 and crop the centered 106x106 safe zone for crisp glyph proportions.
                val raw = monoDrawable.toBitmap(width = 160, height = 160)
                val inset = 27
                val cropSize = 160 - inset * 2
                Bitmap.createBitmap(raw, inset, inset, cropSize, cropSize).asImageBitmap()
            }
        }.getOrNull()
    } else {
        null
    }
    return ExtractedIconBitmaps(fullColor = full, monochromeGlyph = mono)
}

@Composable
private fun rememberDuotoneFilter(targetColor: Color): ColorFilter = remember(targetColor) {
    val desat = ColorMatrix().apply { setToSaturation(0f) }
    val rScale = (targetColor.red * 1.10f).coerceIn(0.18f, 1.15f)
    val gScale = (targetColor.green * 1.10f).coerceIn(0.18f, 1.15f)
    val bScale = (targetColor.blue * 1.10f).coerceIn(0.18f, 1.15f)
    val tint = ColorMatrix(
        floatArrayOf(
            rScale, 0f, 0f, 0f, 0f,
            0f, gScale, 0f, 0f, 0f,
            0f, 0f, bScale, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    tint.timesAssign(desat)
    ColorFilter.colorMatrix(tint)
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
 * Renders an app icon (or a vector drawable fallback such as Solis Sun) harmonized according to [IconVisualStyle].
 * On Android 13+, themed styles automatically leverage [AdaptiveIconDrawable.getMonochrome] for crisp vector glyphs.
 */
@Composable
fun StyledAppIcon(
    drawable: Drawable?,
    @DrawableRes fallbackVectorRes: Int? = null,
    contentDescription: String?,
    iconStyle: IconVisualStyle,
    sizeDp: Int,
    packageKey: String = "",
    modifier: Modifier = Modifier,
) {
    if (iconStyle == IconVisualStyle.HIDDEN) return
    if (drawable == null && fallbackVectorRes == null) return

    val extracted = remember(drawable) { drawable?.let { extractIconBitmaps(it) } }
    val iconSize = sizeDp.dp
    val innerPad = (sizeDp * 0.17f).dp.coerceAtLeast(3.dp)

    when (iconStyle) {
        IconVisualStyle.ORIGINAL -> {
            Box(modifier = modifier.size(iconSize), contentAlignment = Alignment.Center) {
                FullColorIconContent(
                    extracted = extracted,
                    fallbackVectorRes = fallbackVectorRes,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.FROSTED_GLASS -> {
            val shape = RoundedCornerShape(percent = 30)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.42f),
                                Color.White.copy(alpha = 0.08f),
                            ),
                        ),
                        shape = shape,
                    )
                    .padding(innerPad * 0.85f),
                contentAlignment = Alignment.Center,
            ) {
                FullColorIconContent(
                    extracted = extracted,
                    fallbackVectorRes = fallbackVectorRes,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.SOFT_NATURE -> {
            val shape = RoundedCornerShape(percent = 32)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(Color(0xD9162924))
                    .border(1.dp, Color(0x6652796F), shape)
                    .padding(innerPad),
                contentAlignment = Alignment.Center,
            ) {
                ThemedGlyphContent(
                    extracted = extracted,
                    fallbackVectorRes = fallbackVectorRes,
                    glyphColor = Color(0xFFE2ECE7),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.MONOCHROME_BW -> {
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(CircleShape)
                    .background(Color(0xEB141416))
                    .border(1.dp, Color(0x38FFFFFF), CircleShape)
                    .padding(innerPad),
                contentAlignment = Alignment.Center,
            ) {
                ThemedGlyphContent(
                    extracted = extracted,
                    fallbackVectorRes = fallbackVectorRes,
                    glyphColor = Color.White,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.INK_OUTLINE -> {
            val shape = RoundedCornerShape(percent = 30)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(Color(0xFFEAE6DC))
                    .border(1.dp, Color(0x45141414), shape)
                    .padding(innerPad),
                contentAlignment = Alignment.Center,
            ) {
                ThemedGlyphContent(
                    extracted = extracted,
                    fallbackVectorRes = fallbackVectorRes,
                    glyphColor = Color(0xFF141414),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.VIBRANT_POP -> {
            val popColor = remember(packageKey) {
                val idx = abs(packageKey.hashCode()) % PastelNeonColors.size
                PastelNeonColors[idx]
            }
            val shape = RoundedCornerShape(percent = 32)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(popColor.copy(alpha = 0.18f))
                    .border(1.2.dp, popColor.copy(alpha = 0.56f), shape)
                    .padding(innerPad),
                contentAlignment = Alignment.Center,
            ) {
                ThemedGlyphContent(
                    extracted = extracted,
                    fallbackVectorRes = fallbackVectorRes,
                    glyphColor = popColor,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.CARTOON_STICKER -> {
            val fillColor = remember(packageKey) {
                val idx = abs(packageKey.hashCode()) % NeoBrutalKeycapFills.size
                NeoBrutalKeycapFills[idx]
            }
            val shape = RoundedCornerShape(percent = 28)
            val shadowOffset = if (sizeDp <= 24) 1.5.dp else 2.5.dp
            val borderW = if (sizeDp <= 24) 1.3.dp else 1.8.dp
            Box(modifier = modifier.size(iconSize)) {
                // Crisp Neo-Brutalist solid offset ink shadow
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = shadowOffset, y = shadowOffset)
                        .clip(shape)
                        .background(Color(0xFF18181B)),
                )
                // Tactile pastel pop keycap with bold ink outline
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(fillColor)
                        .border(borderW, Color(0xFF18181B), shape)
                        .padding(innerPad),
                    contentAlignment = Alignment.Center,
                ) {
                    ThemedGlyphContent(
                        extracted = extracted,
                        fallbackVectorRes = fallbackVectorRes,
                        glyphColor = Color(0xFF18181B),
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        IconVisualStyle.CHAMPAGNE_LUXE -> {
            val shape = RoundedCornerShape(percent = 28)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(Color(0xEB13161F))
                    .border(0.9.dp, Color(0x78C9A85C), shape)
                    .padding(innerPad),
                contentAlignment = Alignment.Center,
            ) {
                ThemedGlyphContent(
                    extracted = extracted,
                    fallbackVectorRes = fallbackVectorRes,
                    glyphColor = Color(0xFFE6C97A),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.HIDDEN -> Unit
    }
}

@Composable
private fun FullColorIconContent(
    extracted: ExtractedIconBitmaps?,
    @DrawableRes fallbackVectorRes: Int?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    if (extracted != null) {
        Image(
            bitmap = extracted.fullColor,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    } else if (fallbackVectorRes != null) {
        Image(
            painter = painterResource(id = fallbackVectorRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun ThemedGlyphContent(
    extracted: ExtractedIconBitmaps?,
    @DrawableRes fallbackVectorRes: Int?,
    glyphColor: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val srcInTint = remember(glyphColor) { ColorFilter.tint(glyphColor, BlendMode.SrcIn) }
    val duotoneFallback = rememberDuotoneFilter(glyphColor)

    when {
        extracted?.monochromeGlyph != null -> {
            Image(
                bitmap = extracted.monochromeGlyph,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Fit,
                colorFilter = srcInTint,
            )
        }

        extracted != null -> {
            Image(
                bitmap = extracted.fullColor,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Fit,
                colorFilter = duotoneFallback,
            )
        }

        fallbackVectorRes != null -> {
            Image(
                painter = painterResource(id = fallbackVectorRes),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Fit,
                colorFilter = srcInTint,
            )
        }
    }
}
