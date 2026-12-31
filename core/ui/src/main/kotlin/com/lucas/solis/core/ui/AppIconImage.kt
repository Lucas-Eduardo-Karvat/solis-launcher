package com.lucas.solis.core.ui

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lucas.solis.core.model.IconVisualStyle
import kotlin.math.abs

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

private fun deterministicAccent(packageKey: String, palette: List<Color>): Color {
    val idx = abs(packageKey.hashCode()) % palette.size
    return palette[idx]
}

/**
 * Renders a native app icon asynchronously via [AppIconCache] without blocking the UI thread.
 */
@Composable
fun AppIconImage(
    packageKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
) {
    val context = LocalContext.current
    var bitmap by remember(packageKey) { mutableStateOf(AppIconCache.peekBitmap(packageKey)) }

    if (bitmap == null && packageKey.isNotEmpty()) {
        LaunchedEffect(packageKey) {
            val (loaded, _) = AppIconCache.loadIconData(context, packageKey)
            if (loaded != null) bitmap = loaded
        }
    }

    val currentBitmap = bitmap ?: return
    Image(
        bitmap = currentBitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        colorFilter = colorFilter,
    )
}

/**
 * High-performance Solis app icon renderer powered by open-source
 * Lawnicons vector drawables ([LawniconsCatalog]) and off-main-thread [AppIconCache].
 * Zero PackageManager IPC or Bitmap rasterization ever runs on the UI thread.
 */
@Composable
fun StyledAppIcon(
    drawable: Drawable? = null,
    @DrawableRes fallbackVectorRes: Int? = null,
    contentDescription: String?,
    iconStyle: IconVisualStyle,
    sizeDp: Int,
    packageKey: String = "",
    label: String = "",
    externalIconPackPackage: String = "",
    modifier: Modifier = Modifier,
) {
    if (iconStyle == IconVisualStyle.HIDDEN && externalIconPackPackage.isBlank()) return

    val palette = LocalSolisPalette.current
    val iconSize = sizeDp.dp

    // Optional external Play Store icon pack override with smooth fallback to Solis built-in style
    if (externalIconPackPackage.isNotBlank() && packageKey.isNotEmpty() && fallbackVectorRes == null) {
        val context = LocalContext.current
        val basePkg = remember(packageKey) { packageKey.substringBefore('#') }
        var packBitmap by remember(externalIconPackPackage, basePkg) {
            mutableStateOf(ExternalIconPackManager.peekBitmap(externalIconPackPackage, basePkg))
        }
        if (packBitmap == null) {
            LaunchedEffect(externalIconPackPackage, basePkg) {
                packBitmap = ExternalIconPackManager.loadExternalPackIcon(
                    context = context,
                    packPackage = externalIconPackPackage,
                    targetPackage = basePkg,
                )
            }
        }
        val loadedPackIcon = packBitmap
        if (loadedPackIcon != null) {
            Box(modifier = modifier.size(iconSize), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = loadedPackIcon,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }
            return
        }
    }

    if (iconStyle == IconVisualStyle.HIDDEN) return
    val lawnVectorRes = remember(packageKey, label, fallbackVectorRes) {
        fallbackVectorRes ?: LawniconsCatalog.resolve(packageKey, label)
    }

    when (iconStyle) {
        IconVisualStyle.LAWN_LINE -> {
            // Single crisp borderless vector draw (no redundant double shadow pass)
            val tintFilter = remember(palette.iconLineTint) {
                ColorFilter.tint(palette.iconLineTint, BlendMode.SrcIn)
            }
            val glyphSize = (sizeDp * 0.78f).dp
            Box(
                modifier = modifier.size(iconSize),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = lawnVectorRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.size(glyphSize),
                    contentScale = ContentScale.Fit,
                    colorFilter = tintFilter,
                )
            }
        }

        IconVisualStyle.SOLIS_DOTS -> {
            // Distraction-free Solis Dots (async accent via AppIconCache)
            val context = LocalContext.current
            var dotColor by remember(packageKey) {
                mutableStateOf(
                    AppIconCache.peekAccent(packageKey)
                        ?: deterministicAccent(packageKey, PastelAccentPalette),
                )
            }
            if (packageKey.isNotEmpty() && AppIconCache.peekAccent(packageKey) == null) {
                LaunchedEffect(packageKey) {
                    val (_, sampled) = AppIconCache.loadIconData(context, packageKey)
                    if (sampled != null) dotColor = sampled
                }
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

        IconVisualStyle.SOLIS_GOLD -> {
            // Warm obsidian squircle with golden accent border and luminous glyph
            val shape = remember { RoundedCornerShape(percent = 33) }
            val pad = (sizeDp * 0.21f).dp.coerceAtLeast(3.dp)
            val ringBrush = remember(palette.accent) {
                Brush.linearGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.78f),
                        palette.accent.copy(alpha = 0.22f),
                    ),
                )
            }
            val tintFilter = remember(palette.accent) {
                ColorFilter.tint(palette.accent, BlendMode.SrcIn)
            }
            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(Color(0xE612151E))
                    .border(width = 1.dp, brush = ringBrush, shape = shape)
                    .padding(pad),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = lawnVectorRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    colorFilter = tintFilter,
                )
            }
        }

        IconVisualStyle.SOFT_STICKER -> {
            // Clean die-cut soft ivory sticker with vibrant tinted vector glyph (async accent)
            val context = LocalContext.current
            var accentColor by remember(packageKey) {
                mutableStateOf(
                    AppIconCache.peekAccent(packageKey)
                        ?: deterministicAccent(packageKey, StickerAccentPalette),
                )
            }
            if (packageKey.isNotEmpty() && AppIconCache.peekAccent(packageKey) == null) {
                LaunchedEffect(packageKey) {
                    val (_, sampled) = AppIconCache.loadIconData(context, packageKey)
                    if (sampled != null) accentColor = sampled
                }
            }

            val shape = remember { RoundedCornerShape(percent = 36) }
            val pad = (sizeDp * 0.19f).dp.coerceAtLeast(3.dp)
            val tintFilter = remember(accentColor) { ColorFilter.tint(accentColor, BlendMode.SrcIn) }
            Box(modifier = modifier.size(iconSize)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = 1.5.dp)
                        .clip(shape)
                        .background(Color.Black.copy(alpha = 0.20f)),
                )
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
                        colorFilter = tintFilter,
                    )
                }
            }
        }

        IconVisualStyle.PASTEL_TONAL -> {
            // Borderless Material You soft tonal capsule with matching pastel vector glyph
            val pastelColor = remember(packageKey) {
                deterministicAccent(packageKey, PastelAccentPalette)
            }
            val shape = remember { RoundedCornerShape(percent = 35) }
            val pad = (sizeDp * 0.20f).dp.coerceAtLeast(3.dp)
            val tintFilter = remember(pastelColor) { ColorFilter.tint(pastelColor, BlendMode.SrcIn) }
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
                    colorFilter = tintFilter,
                )
            }
        }

        IconVisualStyle.FROSTED_GLASS -> {
            // Translucent frosted squircle with memoized specular border brush + crisp vector glyph
            val shape = remember { RoundedCornerShape(percent = 32) }
            val pad = (sizeDp * 0.20f).dp.coerceAtLeast(3.dp)
            val glassTint = if (palette.useDarkText) Color.Black.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.12f)
            val borderBrush = remember(palette.useDarkText) {
                val edgeStart = if (palette.useDarkText) Color.Black.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.44f)
                val edgeEnd = if (palette.useDarkText) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.08f)
                Brush.linearGradient(colors = listOf(edgeStart, edgeEnd))
            }
            val tintFilter = remember(palette.iconLineTint) {
                ColorFilter.tint(palette.iconLineTint, BlendMode.SrcIn)
            }

            Box(
                modifier = modifier
                    .size(iconSize)
                    .clip(shape)
                    .background(glassTint)
                    .border(
                        width = 0.8.dp,
                        brush = borderBrush,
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
                    colorFilter = tintFilter,
                )
            }
        }

        IconVisualStyle.ORIGINAL -> {
            val context = LocalContext.current
            var nativeBitmap: ImageBitmap? by remember(packageKey) {
                mutableStateOf(AppIconCache.peekBitmap(packageKey))
            }
            if (nativeBitmap == null && packageKey.isNotEmpty() && fallbackVectorRes == null) {
                LaunchedEffect(packageKey) {
                    val (loaded, _) = AppIconCache.loadIconData(context, packageKey)
                    if (loaded != null) nativeBitmap = loaded
                }
            }

            Box(modifier = modifier.size(iconSize), contentAlignment = Alignment.Center) {
                val bmp = nativeBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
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
