package com.lucas.solis.feature.launcher

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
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
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetWaveIntensity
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
 * Trailing symbol at the bottom of the alphabet rail jumping directly to the Solis apps section.
 */
const val SOLIS_SUN: Char = '☀'

/**
 * Slim edge touch strip width for the alphabet rail, shared with LauncherScreen so
 * pull-down-to-search excludes the exact alphabet touch zone and tapping apps near
 * the edge never triggers the rail accidentally.
 */
val ALPHABET_TOUCH_WIDTH = 40.dp

/**
 * Computes an ergonomic one-handed thumb-zone vertical span that keeps a comfortable upper
 * ceiling ([topSafeMarginPx]) while stretching slightly further downward ([bottomSafeMarginPx])
 * so every letter (★, A-Z, ☀) has airy, non-crowded vertical spacing.
 *
 * Returns `Triple(topPx, slotHeightPx, totalSpanPx)`.
 */
internal fun computeThumbZoneSpan(
    containerHeightPx: Int,
    itemCount: Int,
    minSlotPx: Float,
    maxSlotPx: Float,
    minSpanPx: Float,
    maxSpanPx: Float,
    topSafeMarginPx: Float,
    bottomSafeMarginPx: Float = topSafeMarginPx,
): Triple<Float, Float, Float> {
    val safeCount = itemCount.coerceAtLeast(1)
    val usableHeight = (containerHeightPx - topSafeMarginPx - bottomSafeMarginPx)
        .coerceAtLeast(minSlotPx * safeCount)
    val targetSpan = (containerHeightPx * 0.62f)
        .coerceIn(minSpanPx, maxSpanPx)
        .coerceAtMost(usableHeight)
    val slot = (targetSpan / safeCount).coerceIn(minSlotPx, maxSlotPx)
    val totalHeight = slot * safeCount
    // Keep top ceiling comfortable while letting the rail extend gently lower into the thumb arc
    val idealTop = containerHeightPx * 0.58f - totalHeight * 0.5f
    val maxTop = (containerHeightPx - bottomSafeMarginPx - totalHeight).coerceAtLeast(topSafeMarginPx)
    val clampedTop = idealTop.coerceIn(topSafeMarginPx, maxTop)
    return Triple(clampedTop, slot, totalHeight)
}

/**
 * Maps a vertical touch coordinate [y] inside the rail container onto the exact symbol
 * in [letters], clamping touches above the span to ★ and below to ☀.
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
 * [waveCenterYPx], creating a pronounced Niagara-style horizontal arch and scale swell.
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

/**
 * Smooth Gaussian-derivative vertical fanning displacement pushing neighboring letters gently
 * away from the enlarged wave peak so letters never pile up on top of each other.
 */
internal fun computeWaveVerticalSpreadPx(
    itemCenterYPx: Float,
    waveCenterYPx: Float,
    sigmaPx: Float,
    maxSpreadPx: Float,
    waveStrength: Float,
): Float {
    if (waveStrength <= 0.001f || sigmaPx <= 0f || maxSpreadPx <= 0f) return 0f
    val normalizedDist = (itemCenterYPx - waveCenterYPx) / sigmaPx
    return normalizedDist * exp(-0.5f * normalizedDist * normalizedDist) * maxSpreadPx * waveStrength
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
 * Draws a crisp minimalist Solis sun icon (center disc + 8 radiating beams) directly onto
 * the native hardware Canvas with zero allocations.
 */
private fun drawSolisSunIcon(
    canvas: Canvas,
    coreRadiusPx: Float,
    rayInnerPx: Float,
    rayOuterPx: Float,
    fillPaint: Paint,
    rayPaint: Paint,
) {
    canvas.drawCircle(0f, 0f, coreRadiusPx, fillPaint)
    for (i in 0 until 8) {
        val angle = i * (PI / 4.0)
        val c = cos(angle).toFloat()
        val s = sin(angle).toFloat()
        canvas.drawLine(c * rayInnerPx, s * rayInnerPx, c * rayOuterPx, s * rayOuterPx, rayPaint)
    }
}

/**
 * Triggers a light mechanical tick haptic on letter change, strictly honoring the
 * Android system touch-feedback/vibration setting (no ignore flags).
 */
private fun performSystemRespectingTick(view: View) {
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
    } else {
        HapticFeedbackConstants.CLOCK_TICK
    }
    view.performHapticFeedback(constant)
}

/**
 * Ergonomic, customizable 120-FPS single-Canvas ★ + A-Z + ☀ rail:
 * - Keeps a comfortable upper ceiling while extending gently downward so letters never crowd.
 * - Customizable font size, wave intensity, floating bubble, side, visibility, and haptics.
 * - Zero child composables, zero SubcomposeLayout, zero recompositions during scrubbing.
 */
@Composable
fun AlphabetRail(
    letters: List<Char>,
    activeLetter: Char?,
    alwaysVisible: Boolean,
    isRightSide: Boolean,
    fontSize: AlphabetFontSize = AlphabetFontSize.MEDIUM,
    waveIntensity: AlphabetWaveIntensity = AlphabetWaveIntensity.NORMAL,
    hapticsEnabled: Boolean = true,
    onLetterSelected: (symbol: Char, isInitialTouch: Boolean) -> Unit,
    onInteractionEnd: () -> Unit,
    modifier: Modifier = Modifier,
    sharedWaveYPx: MutableFloatState? = null,
) {
    if (letters.isEmpty()) return

    val palette = LocalSolisPalette.current
    val view = LocalView.current
    val density = LocalDensity.current

    var isInteracting by remember { mutableStateOf(false) }
    var containerHeightPx by remember { mutableIntStateOf(1) }

    // Draw-phase-only wave states (never read in Composition -> 0 recompositions per frame!)
    val rawTouchYPx = remember { mutableFloatStateOf(0f) }
    val internalWaveYPx = remember { mutableFloatStateOf(0f) }
    val smoothWaveYPx = sharedWaveYPx ?: internalWaveYPx
    val waveStrength = remember { mutableFloatStateOf(0f) }

    val latestActiveLetter by rememberUpdatedState(activeLetter)
    val latestHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val latestOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val latestOnInteractionEnd by rememberUpdatedState(onInteractionEnd)

    val isVisible = alwaysVisible || isInteracting || activeLetter != null
    val railAlphaState = animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (isVisible) 120 else 260),
        label = "alphabetRailAlpha",
    )
    val hiddenSlidePx = with(density) { (if (isRightSide) 16.dp else -16.dp).toPx() }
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
            val strengthAlpha = 1f - exp(-dtSec * 22f)
            val nextStrength = waveStrength.floatValue + (targetStrength - waveStrength.floatValue) * strengthAlpha
            waveStrength.floatValue = if (!isInteracting && nextStrength < 0.004f) 0f else nextStrength

            val yAlpha = 1f - exp(-dtSec * 36f)
            smoothWaveYPx.floatValue += (rawTouchYPx.floatValue - smoothWaveYPx.floatValue) * yAlpha

            if (!isInteracting && waveStrength.floatValue == 0f) {
                break
            }
        }
    }

    val topSafeMarginPx = with(density) { 92.dp.toPx() }
    val bottomSafeMarginPx = with(density) { 28.dp.toPx() }
    val minSlotPx = with(density) { 17.5.dp.toPx() }
    val maxSlotPx = with(density) { 28.dp.toPx() }
    val minSpanPx = with(density) { 300.dp.toPx() }
    val maxSpanPx = with(density) { 560.dp.toPx() }
    val edgeInsetPx = with(density) { 20.dp.toPx() }

    val waveSigmaPx = with(density) { 64.dp.toPx() }
    val maxWaveArchPx = with(density) { waveIntensity.maxArchDp.dp.toPx() }
    val maxVerticalSpreadPx = with(density) { waveIntensity.verticalSpreadDp.dp.toPx() }
    val waveScaleDelta = (waveIntensity.maxScale - 1f).coerceAtLeast(0f)
    val activeHaloRadiusPx = with(density) { 14.dp.toPx() }
    val activeHaloStrokePx = with(density) { 1.25.dp.toPx() }
    val waveDirection = if (isRightSide) -1f else 1f

    fun computeSpan(): Triple<Float, Float, Float> = computeThumbZoneSpan(
        containerHeightPx = containerHeightPx,
        itemCount = letters.size,
        minSlotPx = minSlotPx,
        maxSlotPx = maxSlotPx,
        minSpanPx = minSpanPx,
        maxSpanPx = maxSpanPx,
        topSafeMarginPx = topSafeMarginPx,
        bottomSafeMarginPx = bottomSafeMarginPx,
    )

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
    val surfaceArgb = palette.surface.toArgb()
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
                    val (spanTop, spanSlot, spanHeight) = computeSpan()
                    val verticalPad = spanSlot * 1.5f
                    if (down.position.y < spanTop - verticalPad ||
                        down.position.y > spanTop + spanHeight + verticalPad
                    ) {
                        return@awaitEachGesture
                    }
                    down.consume()
                    val clampedStart = clampToSpan(down.position.y)
                    rawTouchYPx.floatValue = clampedStart
                    smoothWaveYPx.floatValue = clampedStart
                    isInteracting = true

                    var lastSelected = letterForY(down.position.y)
                    if (latestHapticsEnabled) performSystemRespectingTick(view)
                    latestOnLetterSelected(lastSelected, true)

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
                            if (latestHapticsEnabled) performSystemRespectingTick(view)
                            lastSelected = ch
                            latestOnLetterSelected(ch, false)
                        }
                    }

                    isInteracting = false
                    latestOnInteractionEnd()
                }
            }
            .drawWithCache {
                val baseTextSizePx = fontSize.sizeSp.sp.toPx()
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                    textAlign = Paint.Align.CENTER
                    textSize = baseTextSizePx
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    if (useShadow) {
                        setShadowLayer(5f, 0f, 1.2f, 0x99000000.toInt())
                    }
                }
                val symbolFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                }
                val sunRayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.15.dp.toPx()
                    strokeCap = Paint.Cap.ROUND
                }
                val haloFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                }
                val haloRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = activeHaloStrokePx
                }
                val iconScaleFactor = (fontSize.sizeSp / 10f).coerceIn(0.85f, 1.15f)
                val starPath = buildStarPath(
                    outerRadiusPx = 5.6.dp.toPx() * iconScaleFactor,
                    innerRadiusPx = 2.4.dp.toPx() * iconScaleFactor,
                )
                val sunCorePx = 2.4.dp.toPx() * iconScaleFactor
                val sunRayInnerPx = 3.8.dp.toPx() * iconScaleFactor
                val sunRayOuterPx = 5.6.dp.toPx() * iconScaleFactor

                val fontMetrics = textPaint.fontMetrics
                val baselineShift = -(fontMetrics.ascent + fontMetrics.descent) * 0.5f

                onDrawBehind {
                    val overallAlpha = railAlphaState.value
                    if (overallAlpha <= 0.01f) return@onDrawBehind

                    val slideX = railTranslationXState.value
                    val strength = waveStrength.floatValue
                    val waveY = smoothWaveYPx.floatValue
                    val currentActive = latestActiveLetter

                    val (top, slot, _) = computeSpan()
                    val baseCenterX = (if (isRightSide) size.width - edgeInsetPx else edgeInsetPx) + slideX
                    val restingAlpha = lerp(0.80f, 0.36f, strength)

                    drawIntoCanvas { canvas ->
                        val native = canvas.nativeCanvas
                        for (i in letters.indices) {
                            val letter = letters[i]
                            val itemCenterY = top + (i + 0.5f) * slot
                            val wave = computeAlphabetWaveFactor(
                                itemCenterYPx = itemCenterY,
                                waveCenterYPx = waveY,
                                sigmaPx = waveSigmaPx,
                                waveStrength = strength,
                            )
                            val verticalFanY = computeWaveVerticalSpreadPx(
                                itemCenterYPx = itemCenterY,
                                waveCenterYPx = waveY,
                                sigmaPx = waveSigmaPx,
                                maxSpreadPx = maxVerticalSpreadPx,
                                waveStrength = strength,
                            )

                            val isActive = letter == currentActive
                            val x = baseCenterX + waveDirection * maxWaveArchPx * wave
                            val y = itemCenterY + verticalFanY
                            val scale = 1f + waveScaleDelta * wave
                            val finalAlpha = (lerp(restingAlpha, 1f, wave) * overallAlpha * 255f)
                                .toInt()
                                .coerceIn(0, 255)

                            native.save()
                            native.translate(x, y)

                            // High-contrast circular focus ring behind active symbol
                            if (isActive && strength > 0.10f) {
                                val haloVisibility = (strength * overallAlpha).coerceIn(0f, 1f)
                                haloFillPaint.color = surfaceArgb
                                haloFillPaint.alpha = (haloVisibility * 0.88f * 255f).toInt()
                                native.drawCircle(0f, 0f, activeHaloRadiusPx, haloFillPaint)

                                haloRingPaint.color = accentArgb
                                haloRingPaint.alpha = (haloVisibility * 0.90f * 255f).toInt()
                                native.drawCircle(0f, 0f, activeHaloRadiusPx, haloRingPaint)
                            }

                            if (scale != 1f) {
                                native.scale(scale, scale)
                            }

                            when (letter) {
                                FAVORITES_STAR -> {
                                    symbolFillPaint.color = accentArgb
                                    symbolFillPaint.alpha = finalAlpha
                                    native.drawPath(starPath, symbolFillPaint)
                                }

                                SOLIS_SUN -> {
                                    symbolFillPaint.color = accentArgb
                                    symbolFillPaint.alpha = finalAlpha
                                    sunRayPaint.color = accentArgb
                                    sunRayPaint.alpha = finalAlpha
                                    drawSolisSunIcon(
                                        canvas = native,
                                        coreRadiusPx = sunCorePx,
                                        rayInnerPx = sunRayInnerPx,
                                        rayOuterPx = sunRayOuterPx,
                                        fillPaint = symbolFillPaint,
                                        rayPaint = sunRayPaint,
                                    )
                                }

                                else -> {
                                    textPaint.color = if (isActive && strength > 0.15f) {
                                        accentArgb
                                    } else {
                                        lerpArgb(
                                            textPrimaryArgb,
                                            accentArgb,
                                            (wave * 1.25f).coerceIn(0f, 1f),
                                        )
                                    }
                                    textPaint.alpha = finalAlpha
                                    native.drawText(letterStrings[i], 0f, baselineShift, textPaint)
                                }
                            }
                            native.restore()
                        }
                    }
                }
            },
    )
}

/**
 * High-contrast, elevated floating preview badge shown beside the wave crest
 * while scrubbing the [AlphabetRail], rendering crisp vector icons for [FAVORITES_STAR]
 * and [SOLIS_SUN] or the extra-bold accented section letter.
 */
@Composable
fun AlphabetPreviewBubble(
    letter: Char,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current

    Box(
        modifier = modifier
            .size(72.dp)
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                ambientColor = palette.accent.copy(alpha = 0.45f),
                spotColor = palette.accent.copy(alpha = 0.55f),
            )
            .clip(CircleShape)
            .background(palette.surface.copy(alpha = 0.96f))
            .border(2.dp, palette.accent.copy(alpha = 0.88f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = letter,
            transitionSpec = {
                (fadeIn(tween(80)) + scaleIn(initialScale = 0.80f, animationSpec = tween(85)))
                    .togetherWith(fadeOut(tween(60)))
            },
            label = "bubbleSymbol",
        ) { symbol ->
            when (symbol) {
                FAVORITES_STAR -> Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Favoritos",
                    tint = palette.accent,
                    modifier = Modifier.size(32.dp),
                )

                SOLIS_SUN -> Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Solis",
                    tint = palette.accent,
                    modifier = Modifier.size(32.dp),
                )

                else -> Text(
                    text = symbol.toString(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 31.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.accent,
                )
            }
        }
    }
}
