package com.lucas.solis.feature.launcher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.lucas.solis.core.ui.LocalSolisPalette
import kotlinx.coroutines.launch
import kotlin.math.exp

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

/**
 * Tall, borderless, background-free ★ + A-Z quick-index rail with a fluid Niagara-style
 * Gaussian wave animation as the user glides up or down along the edge.
 *
 * When [alwaysVisible] is false (default), the invisible 80dp × fillMaxHeight edge touch
 * zone stays mounted and smoothly fades & glides in the instant the user touches the edge.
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
    val scope = rememberCoroutineScope()

    var isInteracting by remember { mutableStateOf(false) }
    var itemsTopPx by remember { mutableFloatStateOf(0f) }
    var itemsHeightPx by remember { mutableIntStateOf(1) }

    // Continuous wave peak Y (snaps instantly on touch-down, glides smoothly on drag)
    val waveCenterY = remember { Animatable(0f) }
    val waveStrength by animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 380f,
        ),
        label = "alphabetWaveStrength",
    )

    val latestActiveLetter by rememberUpdatedState(activeLetter)
    val latestOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val latestOnInteractionEnd by rememberUpdatedState(onInteractionEnd)

    val isVisible = alwaysVisible || isInteracting || activeLetter != null
    val railAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (isVisible) 140 else 280),
        label = "alphabetRailAlpha",
    )
    val hiddenSlidePx = with(density) { (if (isRightSide) 14.dp else -14.dp).toPx() }
    val railTranslationX by animateFloatAsState(
        targetValue = if (isVisible) 0f else hiddenSlidePx,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "alphabetRailSlideX",
    )

    val waveSigmaPx = with(density) { 68.dp.toPx() }
    val maxWaveArchPx = with(density) { 38.dp.toPx() }
    val waveDirection = if (isRightSide) -1f else 1f
    val letterShadow = if (palette.useTextShadow) {
        Shadow(
            color = Color.Black.copy(alpha = 0.58f),
            offset = Offset(0f, 1.5f),
            blurRadius = 6f,
        )
    } else {
        null
    }

    fun clampYToItems(y: Float): Float {
        val bottom = itemsTopPx + itemsHeightPx.toFloat()
        return y.coerceIn(itemsTopPx, bottom.coerceAtLeast(itemsTopPx))
    }

    fun letterForY(y: Float): Char = mapTouchYToAlphabetSymbol(
        y = y,
        itemsTopPx = itemsTopPx,
        itemsHeightPx = itemsHeightPx,
        letters = letters,
    )

    // Wide, full-height invisible edge touch zone remains mounted even when hidden
    BoxWithConstraints(
        modifier = modifier
            .width(ALPHABET_TOUCH_WIDTH)
            .fillMaxHeight()
            .pointerInput(letters) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    isInteracting = true

                    val startY = clampYToItems(down.position.y)
                    scope.launch { waveCenterY.snapTo(startY) }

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

                        val targetY = clampYToItems(activeChange.position.y)
                        scope.launch {
                            waveCenterY.animateTo(
                                targetValue = targetY,
                                animationSpec = spring(
                                    dampingRatio = 0.88f,
                                    stiffness = 780f,
                                ),
                            )
                        }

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
            },
        contentAlignment = if (isRightSide) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        val verticalMargin = 28.dp
        val availableHeight = (maxHeight - verticalMargin * 2).coerceAtLeast(220.dp)
        val slotHeight = (availableHeight / letters.size).coerceIn(20.dp, 50.dp)
        val slotHeightPx = with(density) { slotHeight.toPx() }

        // Pure floating letters (no background, no border) spanning generously down the edge
        Column(
            modifier = Modifier
                .padding(
                    end = if (isRightSide) 14.dp else 0.dp,
                    start = if (isRightSide) 0.dp else 14.dp,
                )
                .onGloballyPositioned { coords ->
                    itemsTopPx = coords.positionInParent().y
                    itemsHeightPx = coords.size.height.coerceAtLeast(1)
                }
                .graphicsLayer {
                    alpha = railAlpha
                    translationX = railTranslationX
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            letters.forEachIndexed { index, letter ->
                val itemCenterYPx = itemsTopPx + (index + 0.5f) * slotHeightPx
                val wave = computeAlphabetWaveFactor(
                    itemCenterYPx = itemCenterYPx,
                    waveCenterYPx = waveCenterY.value,
                    sigmaPx = waveSigmaPx,
                    waveStrength = waveStrength,
                )

                val itemScale = 1f + 0.65f * wave
                val itemArchX = waveDirection * maxWaveArchPx * wave
                val restingAlpha = lerp(0.80f, 0.44f, waveStrength)
                val itemAlpha = lerp(restingAlpha, 1f, wave)

                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(slotHeight)
                        .graphicsLayer {
                            translationX = itemArchX
                            scaleX = itemScale
                            scaleY = itemScale
                            alpha = itemAlpha
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (letter == FAVORITES_STAR) {
                        val starColor = lerpColor(
                            palette.accent.copy(alpha = 0.85f),
                            palette.accent,
                            wave,
                        )
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Favoritos",
                            tint = starColor,
                            modifier = Modifier.size(14.dp),
                        )
                    } else {
                        val textColor = lerpColor(
                            palette.textPrimary,
                            palette.accent,
                            (wave * 1.15f).coerceIn(0f, 1f),
                        )
                        Text(
                            text = letter.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = if (wave > 0.52f) FontWeight.Bold else FontWeight.Medium,
                                lineHeight = 14.sp,
                                shadow = letterShadow,
                            ),
                            color = textColor,
                        )
                    }
                }
            }
        }
    }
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
