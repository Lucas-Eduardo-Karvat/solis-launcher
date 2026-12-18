package com.lucas.solis.core.ui

import android.graphics.drawable.Drawable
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.lucas.solis.core.model.IconVisualStyle
import kotlin.math.abs

private val VibrantPopColors = listOf(
    Color(0xFFFF5E7E),
    Color(0xFFFFB84D),
    Color(0xFF00D2FF),
    Color(0xFFA855F7),
    Color(0xFF34D399),
    Color(0xFFFB7185),
)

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
 * Renders an app icon (or a vector drawable fallback such as Solis Sun) styled according to [IconVisualStyle].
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

    val iconSize = sizeDp.dp

    when (iconStyle) {
        IconVisualStyle.ORIGINAL -> {
            Box(modifier = modifier.size(iconSize), contentAlignment = Alignment.Center) {
                RenderIconContent(
                    drawable = drawable,
                    fallbackVectorRes = fallbackVectorRes,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.SOFT_NATURE -> {
            val shape = RoundedCornerShape(percent = 34)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(Color(0x388AB17D))
                    .border(1.dp, Color(0x66E9C46A), shape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center,
            ) {
                RenderIconContent(
                    drawable = drawable,
                    fallbackVectorRes = fallbackVectorRes,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.MONOCHROME_BW -> {
            val bwFilter = remember {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            }
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center,
            ) {
                RenderIconContent(
                    drawable = drawable,
                    fallbackVectorRes = fallbackVectorRes,
                    contentDescription = contentDescription,
                    colorFilter = bwFilter,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.VIBRANT_POP -> {
            val popColor = remember(packageKey) {
                val idx = abs(packageKey.hashCode()) % VibrantPopColors.size
                VibrantPopColors[idx]
            }
            val shape = RoundedCornerShape(percent = 38)
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(popColor.copy(alpha = 0.24f))
                    .border(1.5.dp, popColor.copy(alpha = 0.72f), shape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center,
            ) {
                RenderIconContent(
                    drawable = drawable,
                    fallbackVectorRes = fallbackVectorRes,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.CARTOON_STICKER -> {
            val shape = RoundedCornerShape(11.dp)
            val boostFilter = remember {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.25f) })
            }
            Box(modifier = modifier.size(iconSize)) {
                // Hard comic offset drop-shadow
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = 2.dp, y = 2.dp)
                        .clip(shape)
                        .background(Color(0xFF18181B)),
                )
                // Cream sticker card with thick black comic border
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(Color(0xFFFFFBEB))
                        .border(2.dp, Color(0xFF18181B), shape)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    RenderIconContent(
                        drawable = drawable,
                        fallbackVectorRes = fallbackVectorRes,
                        contentDescription = contentDescription,
                        colorFilter = boostFilter,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        IconVisualStyle.CHAMPAGNE_LUXE -> {
            val shape = RoundedCornerShape(10.dp)
            val champagneFilter = remember {
                // Desaturate and tint warm champagne gold (R=1.0, G=0.86, B=0.56)
                val sat = ColorMatrix().apply { setToSaturation(0f) }
                val tint = ColorMatrix(
                    floatArrayOf(
                        1.05f, 0f, 0f, 0f, 10f,
                        0f, 0.88f, 0f, 0f, 4f,
                        0f, 0f, 0.54f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                )
                tint.timesAssign(sat)
                ColorFilter.colorMatrix(tint)
            }
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(Color(0xCC161922))
                    .border(1.dp, Color(0x8CD4AF37), shape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center,
            ) {
                RenderIconContent(
                    drawable = drawable,
                    fallbackVectorRes = fallbackVectorRes,
                    contentDescription = contentDescription,
                    colorFilter = champagneFilter,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        IconVisualStyle.HIDDEN -> Unit
    }
}

@Composable
private fun RenderIconContent(
    drawable: Drawable?,
    @DrawableRes fallbackVectorRes: Int?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
) {
    if (drawable != null) {
        AppIconImage(
            drawable = drawable,
            contentDescription = contentDescription,
            modifier = modifier,
            colorFilter = colorFilter,
        )
    } else if (fallbackVectorRes != null) {
        Image(
            painter = painterResource(id = fallbackVectorRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Fit,
            colorFilter = colorFilter,
        )
    }
}
