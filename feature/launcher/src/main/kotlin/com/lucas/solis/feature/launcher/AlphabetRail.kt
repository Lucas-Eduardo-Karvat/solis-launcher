package com.lucas.solis.feature.launcher

import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.lucas.solis.core.ui.LocalSolisPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Leading symbol on the alphabet rail representing the Favorites section at the top of the list.
 */
const val FAVORITES_STAR: Char = '★'

/**
 * Invisible full-height edge touch strip width for the alphabet rail, shared with
 * LauncherScreen so pull-down-to-search excludes the exact alphabet touch zone.
 */
val ALPHABET_TOUCH_WIDTH = 80.dp

/**
 * Maps a vertical touch coordinate [y] inside the full-height rail container onto the
 * exact symbol in [letters], clamping touches above the first slot to the first symbol
 * (★) and touches below the last slot to the last symbol.
 */
internal fun mapTouchYToAlphabetSymbol(
    y: Float,
    itemsTopPx: Float,
    itemsHeightPx: Int,
    letters: List<Char>,
): Char {
    require(letters.isNotEmpty()) { "letters must not be empty" }
    val safeHeight = itemsHeightPx.coerceAtLeast(1).toFloat()
    val fraction = ((y - itemsTopPx) / safeHeight).coerceIn(0f, 0.9999f)
    val index = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
    return letters[index]
}

/**
 * Smooth Gaussian bell-curve wave factor in [0f, 1f] based on vertical distance from
 * [waveCenterYPx], creating a fluid Niagara-style wave arch across neighboring letters
 * as the user glides up or down the rail.
 */
internal fun computeAlphabetWaveFactor(
    itemCenterYPx: Float,
    waveCenterYPx: Float,
    sigmaPx: Float,
    waveStrength: Float,
): Float {
    if (waveStrength <= 0.001f || sigmaPx <= 0f) return 0f
    val normalizedDist = (itemCenterYPx - waveCenterYPx) / sigmaPx
    val bell = exp(-0.5f * normalizedDist * normalizedDist)
    return (bell * waveStrength).coerceIn(0f, 1f)
}

private fun lerpArgb(startArgb: Int, endArgb: Int, fraction: Float): Int {
    val t = fraction.coerceIn(0f, 1f)
    val a1 = (startArgb ushr 24) and 0xFF
    val r1 = (startArgb ushr 16) and 0xFF
    val g1 = (startArgb ushr 8) and 0xFF
    val b1 = startArgb and 0xFF
    val a2 = (endArgb ushr 24) and 0xFF
    val r2 = (endArgb ushr 16) and 0xFF
    val g2 = (endArgb ushr 8) and 0xFF
    val b2 = endArgb and 0xFF
    val a = (a1 + (a2 - a1) * t).toInt()
    val r = (r1 + (r2 - r1) * t).toInt()
    val g = (g1 + (g2 - g1) * t).toInt()
    val b = (b1 + (b2 - b1) * t).toInt()
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

private fun buildStarPath(outerRadiusPx: Float, innerRadiusPx: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val radius = if (i % 2 == 0) outerRadiusPx else innerRadiusPx
        val x = (cos(angleRad) * radius).toFloat()
        val y = (sin(angleRad) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/**
 * Ultra-lightweight 120-FPS single-Canvas ★ + A-Z rail:
 * - Zero child composables, zero SubcomposeLayout, zero recompositions during wave scrubbing.
 * - Borderless, background-free floating letters spanning the usable vertical screen height.
 * - Single frame-synchronized [withFrameNanos] wave filter driving a fluid Gaussian wave arch.
 */
@Composable
fun AlphabetRail(
    letters: List<Char>,
    activeLetter: Char?,
    alwaysVisible: Boolean,
    isRightSide: Boolean,
    onLetterSelected: (Char) -> Unit,
    onInteractionEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return

    val palette = LocalSolisPalette.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var isInteracting by remember { mutableStateOf(false) }
    var containerHeightPx by remember { mutableIntStateOf(1) }

    // Draw-phase-only wave states (never read in Composition -> 0 recompositions per frame!)
    val rawTouchYPx = remember { mutableFloatStateOf(0f) }
    val smoothWaveYPx = remember { mutableFloatStateOf(0f) }
    val waveStrength = remember { mutableFloatStateOf(0f) }

    val latestActiveLetter by rememberUpdatedState(activeLetter)
    val latestOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val latestOnInteractionEnd by rememberUpdatedState(onInteractionEnd)

    val isVisible = alwaysVisible || isInteracting || activeLetter != null
    val railAlphaState = animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (isVisible) 130 else 260),
        label = "alphabetRailAlpha",
    )
    val hiddenSlidePx = with(density) { (if (isRightSide) 14.dp else -14.dp).toPx() }
    val railTranslationXState = animateFloatAsState(
        targetValue = if (isVisible) 0f else hiddenSlidePx,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "alphabetRailSlideX",
    )

    // Frame-rate-independent wave smoothing loop running ONLY while active or settling
    LaunchedEffect(isInteracting) {
        var lastNanos = 0L
        while (true) {
            val frameNanos = withFrameNanos { it }
            val dtSec = if (lastNanos == 0L) {
                0.016f
            } else {
                ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            }
            lastNanos = frameNanos

            val targetStrength = if (isInteracting) 1f else 0f
            val strengthAlpha = 1f - exp(-dtSec * 20f)
            val nextStrength = waveStrength.floatValue + (targetStrength - waveStrength.floatValue) * strengthAlpha
            waveStrength.floatValue = if (!isInteracting && nextStrength < 0.004f) 0f else nextStrength

            val yAlpha = 1f - exp(-dtSec * 36f)
            smoothWaveYPx.floatValue += (rawTouchYPx.floatValue - smoothWaveYPx.floatValue) * yAlpha

            if (!isInteracting && waveStrength.floatValue == 0f) {
                break
            }
        }
    }

    val verticalMarginPx = with(density) { 28.dp.toPx() }
    val minSlotPx = with(density) { 20.dp.toPx() }
    val maxSlotPx = with(density) { 50.dp.toPx() }
    val edgeInsetPx = with(density) { 22.dp.toPx() }
    val waveSigmaPx = with(density) { 68.dp.toPx() }
    val maxWaveArchPx = with(density) { 38.dp.toPx() }
    val waveDirection = if (isRightSide) -1f else 1f

    fun computeSpan(): Triple<Float, Float, Float> {
        val available = (containerHeightPx - verticalMarginPx * 2f).coerceAtLeast(minSlotPx * letters.size)
        val slot = (available / letters.size).coerceIn(minSlotPx, maxSlotPx)
        val totalHeight = slot * letters.size
        val top = ((containerHeightPx - totalHeight) * 0.5f).coerceAtLeast(verticalMarginPx * 0.5f)
        return Triple(top, slot, totalHeight)
    }

    fun clampToSpan(y: Float): Float {
        val (top, _, totalHeight) = computeSpan()
        return y.coerceIn(top, (top + totalHeight).coerceAtLeast(top))
    }

    fun letterForY(y: Float): Char {
        val (top, _, totalHeight) = computeSpan()
        return mapTouchYToAlphabetSymbol(
            y = y,
            itemsTopPx = top,
            itemsHeightPx = totalHeight.toInt().coerceAtLeast(1),
            letters = letters,
        )
    }

    val textPrimaryArgb = palette.textPrimary.toArgb()
    val accentArgb = palette.accent.toArgb()
    val useShadow = palette.useTextShadow
    val letterStrings = remember(letters) { Array(letters.size) { letters[it].toString() } }

    Spacer(
        modifier = modifier
            .width(ALPHABET_TOUCH_WIDTH)
            .fillMaxHeight()
            .onSizeChanged { containerHeightPx = it.height.coerceAtLeast(1) }
            .pointerInput(letters) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val clampedStart = clampToSpan(down.position.y)
                    rawTouchYPx.floatValue = clampedStart
                    smoothWaveYPx.floatValue = clampedStart
                    isInteracting = true

                    var lastSelected = letterForY(down.position.y)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    latestOnLetterSelected(lastSelected)

                    while (true) {
                        val event = awaitPointerEvent()
                        val activeChange = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                        if (activeChange == null || !activeChange.pressed) {
                            event.changes.forEach { it.consume() }
                            break
                        }
                        activeChange.consume()
                        rawTouchYPx.floatValue = clampToSpan(activeChange.position.y)

                        val ch = letterForY(activeChange.position.y)
                        if (ch != lastSelected && ch != latestActiveLetter) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            lastSelected = ch
                            latestOnLetterSelected(ch)
                        }
                    }

                    isInteracting = false
                    latestOnInteractionEnd()
                }
            }
            .drawWithCache {
                val baseTextSizePx = 12.sp.toPx()
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                    textAlign = Paint.Align.CENTER
                    textSize = baseTextSizePx
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    if (useShadow) {
                        setShadowLayer(6f, 0f, 1.5f, 0x94000000.toInt())
                    }
                }
                val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                }
                val starPath = buildStarPath(
                    outerRadiusPx = 6.8.dp.toPx(),
                    innerRadiusPx = 3.0.dp.toPx(),
                )
                val fontMetrics = textPaint.fontMetrics
                val baselineShift = -(fontMetrics.ascent + fontMetrics.descent) * 0.5f

                onDrawBehind {
                    val overallAlpha = railAlphaState.value
                    if (overallAlpha <= 0.01f) return@onDrawBehind

                    val slideX = railTranslationXState.value
                    val strength = waveStrength.floatValue
                    val waveY = smoothWaveYPx.floatValue

                    val (top, slot, _) = computeSpan()
                    val baseCenterX = (if (isRightSide) size.width - edgeInsetPx else edgeInsetPx) + slideX
                    val restingAlpha = lerp(0.80f, 0.44f, strength)

                    drawIntoCanvas { canvas ->
                        val native = canvas.nativeCanvas
                        for (i in letters.indices) {
                            val itemCenterY = top + (i + 0.5f) * slot
                            val wave = computeAlphabetWaveFactor(
                                itemCenterYPx = itemCenterY,
                                waveCenterYPx = waveY,
                                sigmaPx = waveSigmaPx,
                                waveStrength = strength,
                            )

                            val x = baseCenterX + waveDirection * maxWaveArchPx * wave
                            val scale = 1f + 0.65f * wave
                            val finalAlpha = (lerp(restingAlpha, 1f, wave) * overallAlpha * 255f)
                                .toInt()
                                .coerceIn(0, 255)

                            native.save()
                            native.translate(x, itemCenterY)
                            if (scale != 1f) {
                                native.scale(scale, scale)
                            }

                            if (letters[i] == FAVORITES_STAR) {
                                starPaint.color = accentArgb
                                starPaint.alpha = finalAlpha
                                native.drawPath(starPath, starPaint)
                            } else {
                                textPaint.color = lerpArgb(
                                    textPrimaryArgb,
                                    accentArgb,
                                    (wave * 1.15f).coerceIn(0f, 1f),
                                )
                                textPaint.alpha = finalAlpha
                                native.drawText(letterStrings[i], 0f, baselineShift, textPaint)
                            }
                            native.restore()
                        }
                    }
                }
            },
    )
}

/**
 * Floating preview bubble shown while scrubbing the [AlphabetRail], rendering a crisp
 * vector star for [FAVORITES_STAR] or the bold section letter.
 */
@Composable
fun AlphabetPreviewBubble(
    letter: Char,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current

    Box(
        modifier = modifier
            .size(66.dp)
            .clip(CircleShape)
            .background(palette.surface.copy(alpha = 0.92f))
            .border(1.dp, palette.borderColor.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = letter,
            transitionSpec = {
                (fadeIn(tween(90)) + scaleIn(initialScale = 0.82f, animationSpec = tween(90)))
                    .togetherWith(fadeOut(tween(70)))
            },
            label = "bubbleSymbol",
        ) { symbol ->
            if (symbol == FAVORITES_STAR) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Favoritos",
                    tint = palette.accent,
                    modifier = Modifier.size(30.dp),
                )
            } else {
                Text(
                    text = symbol.toString(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.accent,
                )
            }
        }
    }
}
