package com.lucas.solis.feature.launcher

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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lucas.solis.core.ui.LocalSolisPalette

/**
 * Leading symbol on the alphabet rail representing the Favorites home view.
 */
const val FAVORITES_STAR: Char = '★'

/**
 * Generous full-height edge touch strip width for the alphabet rail, shared with
 * LauncherScreen so pull-down-to-search excludes the exact alphabet touch zone.
 */
val ALPHABET_TOUCH_WIDTH = 80.dp

private val VISUAL_PILL_WIDTH = 46.dp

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
 * Wide, full-vertical ★ + A-Z quick-index rail supporting instant zero-slop touch and drag
 * scrubbing across the entire usable screen height.
 *
 * When [alwaysVisible] is false (default), the 80dp × fillMaxHeight edge touch strip stays
 * mounted invisibly and smoothly slides & fades in the instant the user touches anywhere
 * along the side edge.
 */
@Composable
fun AlphabetRail(
    letters: List<Char>,
    activeLetter: Char?,
    alwaysVisible: Boolean,
    isRightSide: Boolean,
    onLetterSelected: (symbol: Char, touchYInRailPx: Float) -> Unit,
    onInteractionEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return

    val palette = LocalSolisPalette.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    var isInteracting by remember { mutableStateOf(false) }
    var pillTopPx by remember { mutableFloatStateOf(0f) }
    var pillHeightPx by remember { mutableIntStateOf(1) }

    val latestActiveLetter by rememberUpdatedState(activeLetter)
    val latestOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val latestOnInteractionEnd by rememberUpdatedState(onInteractionEnd)

    val isVisible = alwaysVisible || isInteracting || activeLetter != null
    val railAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (isVisible) 130 else 260),
        label = "alphabetRailAlpha",
    )
    val hiddenSlidePx = with(density) { (if (isRightSide) 18.dp else -18.dp).toPx() }
    val railTranslationX by animateFloatAsState(
        targetValue = if (isVisible) 0f else hiddenSlidePx,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "alphabetRailSlideX",
    )

    val verticalMargin = 12.dp
    val pillVerticalPadding = 12.dp
    val pillVerticalPaddingPx = with(density) { pillVerticalPadding.toPx() }

    fun letterForY(y: Float): Char {
        val itemsTopPx = pillTopPx + pillVerticalPaddingPx
        val itemsHeightPx = (pillHeightPx - (pillVerticalPaddingPx * 2f).toInt()).coerceAtLeast(1)
        return mapTouchYToAlphabetSymbol(
            y = y,
            itemsTopPx = itemsTopPx,
            itemsHeightPx = itemsHeightPx,
            letters = letters,
        )
    }

    val capsuleShape = RoundedCornerShape(23.dp)

    // Full-height, generous 80dp edge touch zone remains mounted even when hidden
    BoxWithConstraints(
        modifier = modifier
            .width(ALPHABET_TOUCH_WIDTH)
            .fillMaxHeight()
            .pointerInput(letters) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    isInteracting = true
                    var lastSelected = letterForY(down.position.y)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    latestOnLetterSelected(lastSelected, down.position.y)

                    while (true) {
                        val event = awaitPointerEvent()
                        val activeChange = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                        if (activeChange == null || !activeChange.pressed) {
                            event.changes.forEach { it.consume() }
                            break
                        }
                        activeChange.consume()
                        val ch = letterForY(activeChange.position.y)
                        if (ch != lastSelected && ch != latestActiveLetter) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        lastSelected = ch
                        latestOnLetterSelected(ch, activeChange.position.y)
                    }

                    isInteracting = false
                    latestOnInteractionEnd()
                }
            },
        contentAlignment = if (isRightSide) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        val availablePillHeight = (maxHeight - verticalMargin * 2).coerceAtLeast(180.dp)
        val availableItemsHeight = (availablePillHeight - pillVerticalPadding * 2).coerceAtLeast(120.dp)
        val slotHeight = (availableItemsHeight / letters.size).coerceIn(18.dp, 52.dp)

        Column(
            modifier = Modifier
                .padding(
                    end = if (isRightSide) 8.dp else 0.dp,
                    start = if (isRightSide) 0.dp else 8.dp,
                )
                .onGloballyPositioned { coords ->
                    pillTopPx = coords.positionInParent().y
                    pillHeightPx = coords.size.height.coerceAtLeast(1)
                }
                .graphicsLayer {
                    alpha = railAlpha
                    translationX = railTranslationX
                }
                .width(VISUAL_PILL_WIDTH)
                .clip(capsuleShape)
                .background(palette.surface.copy(alpha = 0.64f))
                .border(0.9.dp, palette.borderColor.copy(alpha = 0.52f), capsuleShape)
                .padding(vertical = pillVerticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            letters.forEach { letter ->
                val isActive = letter == activeLetter
                val itemScale by animateFloatAsState(
                    targetValue = if (isActive) 1.24f else 1f,
                    animationSpec = spring(
                        dampingRatio = 0.62f,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "railItemScale",
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(slotHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(palette.accent.copy(alpha = 0.20f)),
                        )
                    }

                    if (letter == FAVORITES_STAR) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Favoritos",
                            tint = if (isActive) palette.accent else palette.accent.copy(alpha = 0.90f),
                            modifier = Modifier
                                .size(17.dp)
                                .graphicsLayer {
                                    scaleX = itemScale
                                    scaleY = itemScale
                                },
                        )
                        // Subtle bottom divider inside the uniform star slot so hit mapping stays 1:1
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .width(16.dp)
                                .height(1.dp)
                                .background(palette.borderColor.copy(alpha = 0.55f)),
                        )
                    } else {
                        Text(
                            text = letter.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                lineHeight = 16.sp,
                            ),
                            color = if (isActive) {
                                palette.accent
                            } else {
                                palette.textPrimary.copy(alpha = 0.84f)
                            },
                            modifier = Modifier.graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Floating preview bubble shown while scrubbing the [AlphabetRail], gliding vertically
 * alongside the user's thumb and rendering a crisp vector star for [FAVORITES_STAR]
 * or the bold section letter.
 */
@Composable
fun AlphabetPreviewBubble(
    letter: Char,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current

    Box(
        modifier = modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(palette.surface.copy(alpha = 0.94f))
            .border(1.2.dp, palette.borderColor.copy(alpha = 0.75f), CircleShape),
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
                    modifier = Modifier.size(31.dp),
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
