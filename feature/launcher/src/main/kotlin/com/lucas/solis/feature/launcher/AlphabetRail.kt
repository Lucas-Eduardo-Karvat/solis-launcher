package com.lucas.solis.feature.launcher

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lucas.solis.core.ui.LocalSolisPalette

/**
 * Compact, vertically centered A-Z quick-index rail supporting tap and vertical drag scrubbing.
 *
 * When [alwaysVisible] is false (the default), the rail remains mounted as an invisible touch strip
 * along the edge and fades in immediately while the user touches or drags along it.
 */
@Composable
fun AlphabetRail(
    letters: List<Char>,
    activeLetter: Char?,
    alwaysVisible: Boolean,
    onLetterSelected: (Char) -> Unit,
    onInteractionEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return

    val palette = LocalSolisPalette.current
    val haptics = LocalHapticFeedback.current
    var isInteracting by remember { mutableStateOf(false) }
    var railHeightPx by remember { mutableIntStateOf(1) }

    val latestActiveLetter by rememberUpdatedState(activeLetter)
    val latestOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val latestOnInteractionEnd by rememberUpdatedState(onInteractionEnd)

    val railAlpha by animateFloatAsState(
        targetValue = if (alwaysVisible || isInteracting || activeLetter != null) 1f else 0f,
        animationSpec = tween(durationMillis = if (isInteracting) 90 else 220),
        label = "alphabetRailAlpha",
    )

    fun letterForY(y: Float): Char {
        val fraction = (y / railHeightPx.toFloat()).coerceIn(0f, 0.9999f)
        val index = (fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)
        return letters[index]
    }

    val capsuleShape = RoundedCornerShape(16.dp)
    val capsuleModifier = if (palette.isCartoon) {
        Modifier
            .clip(capsuleShape)
            .background(palette.surface.copy(alpha = 0.92f))
            .border(1.5.dp, palette.borderColor, capsuleShape)
    } else {
        Modifier
            .clip(capsuleShape)
            .background(palette.surface.copy(alpha = 0.52f))
            .border(0.75.dp, palette.borderColor.copy(alpha = 0.45f), capsuleShape)
    }

    // Outer touch strip stays mounted even when visually hidden (alpha == 0f)
    Box(
        modifier = modifier
            .width(38.dp)
            .wrapContentHeight()
            .heightIn(min = 240.dp, max = 500.dp)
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
                .graphicsLayer { alpha = railAlpha }
                .then(capsuleModifier)
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            letters.forEach { letter ->
                val isActive = letter == activeLetter
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (isActive) 13.sp else 11.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        lineHeight = 14.sp,
                    ),
                    color = if (isActive) {
                        palette.accent
                    } else {
                        palette.textPrimary.copy(alpha = 0.78f)
                    },
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }
        }
    }
}

/**
 * Floating preview bubble shown while scrubbing the [AlphabetRail].
 */
@Composable
fun AlphabetPreviewBubble(
    letter: Char,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    val bubbleBorder = if (palette.isCartoon) 2.dp else 1.dp

    Box(
        modifier = modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(palette.surface)
            .border(bubbleBorder, palette.borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter.toString(),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = palette.accent,
        )
    }
}
