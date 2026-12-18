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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
 * Compact, vertically centered ★ + A-Z quick-index rail supporting tap and smooth drag scrubbing.
 *
 * When [alwaysVisible] is false (default), the edge touch strip stays mounted invisibly and
 * smoothly fades & slides in as soon as the user touches or drags along the screen edge.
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
    var railHeightPx by remember { mutableIntStateOf(1) }

    val latestActiveLetter by rememberUpdatedState(activeLetter)
    val latestOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val latestOnInteractionEnd by rememberUpdatedState(onInteractionEnd)

    val isVisible = alwaysVisible || isInteracting || activeLetter != null
    val railAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (isVisible) 140 else 260),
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

    fun letterForY(y: Float): Char {
        val fraction = (y / railHeightPx.toFloat()).coerceIn(0f, 0.9999f)
        val index = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
        return letters[index]
    }

    val capsuleShape = RoundedCornerShape(18.dp)

    // Outer edge touch strip remains mounted even when hidden so touch/drag always activates smoothly
    Box(
        modifier = modifier
            .width(42.dp)
            .wrapContentHeight()
            .heightIn(min = 250.dp, max = 520.dp)
            .onGloballyPositioned { coords ->
                railHeightPx = coords.size.height.coerceAtLeast(1)
            }
            .pointerInput(letters) {
                detectTapGestures(
                    onTap = { offset ->
                        val ch = letterForY(offset.y)
                        isInteracting = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnLetterSelected(ch)
                        isInteracting = false
                        latestOnInteractionEnd()
                    },
                )
            }
            .pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        isInteracting = true
                        val ch = letterForY(offset.y)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnLetterSelected(ch)
                    },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val ch = letterForY(change.position.y)
                        if (ch != latestActiveLetter) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnLetterSelected(ch)
                        }
                    },
                    onDragEnd = {
                        isInteracting = false
                        latestOnInteractionEnd()
                    },
                    onDragCancel = {
                        isInteracting = false
                        latestOnInteractionEnd()
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .graphicsLayer {
                    alpha = railAlpha
                    translationX = railTranslationX
                }
                .clip(capsuleShape)
                .background(palette.surface.copy(alpha = 0.56f))
                .border(0.75.dp, palette.borderColor.copy(alpha = 0.45f), capsuleShape)
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            letters.forEach { letter ->
                val isActive = letter == activeLetter
                val itemScale by animateFloatAsState(
                    targetValue = if (isActive) 1.30f else 1f,
                    animationSpec = spring(
                        dampingRatio = 0.65f,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "railItemScale",
                )

                if (letter == FAVORITES_STAR) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Favoritos",
                        tint = if (isActive) palette.accent else palette.accent.copy(alpha = 0.88f),
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .size(13.dp)
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            },
                    )
                    // Subtle separator dot between ★ Favorites and alphabetical letters
                    Box(
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .size(2.5.dp)
                            .clip(CircleShape)
                            .background(palette.textSecondary.copy(alpha = 0.45f)),
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                } else {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            lineHeight = 14.sp,
                        ),
                        color = if (isActive) {
                            palette.accent
                        } else {
                            palette.textPrimary.copy(alpha = 0.78f)
                        },
                        modifier = Modifier
                            .padding(vertical = 1.dp)
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            },
                    )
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
