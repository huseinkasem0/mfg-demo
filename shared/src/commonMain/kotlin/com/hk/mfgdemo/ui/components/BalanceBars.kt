package com.hk.mfgdemo.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.hk.mfgdemo.ui.motion.rememberReveal
import com.hk.mfgdemo.ui.theme.BarPaint

/**
 * The logo's bars as the balance of each day, oldest first. Slide a finger along them to look at a day.
 * Heights start from zero, so they compare honestly.
 */
@Composable
fun BalanceBars(
    values: List<Long>,
    selected: Int,
    onSelect: (Int) -> Unit,
    description: String,
    bar: BarPaint,
    selectedBar: BarPaint,
    modifier: Modifier = Modifier,
) {
    val reveal = rememberReveal(1000)
    val haptics = LocalHapticFeedback.current
    val current by rememberUpdatedState(selected)
    val select by rememberUpdatedState(onSelect)
    val highest = values.max().coerceAtLeast(1)
    val heights = values.map { animateFloatAsState(it.toFloat() / highest, spring(stiffness = Spring.StiffnessLow)).value }

    Canvas(
        modifier
            .semantics { contentDescription = description }
            .pointerInput(values.size) {
                fun pick(x: Float) {
                    val index = (x / size.width * values.size).toInt().coerceIn(0, values.lastIndex)
                    if (index != current) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        select(index)
                    }
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pick(down.position.x)
                    // Follow the finger sideways. An up or down move still scrolls the page.
                    val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    if (drag != null) {
                        horizontalDrag(drag.id) { change ->
                            change.consume()
                            pick(change.position.x)
                        }
                    } else {
                        waitForUpOrCancellation()
                    }
                    select(values.lastIndex)
                }
            },
    ) {
        val slot = size.width / values.size
        val barWidth = slot * 0.66f
        heights.forEachIndexed { index, share ->
            val delay = index.toFloat() / heights.size * 0.5f
            val grown = ((reveal - delay) / 0.5f).coerceIn(0f, 1f)
            val height = (size.height * share * grown).coerceAtLeast(barWidth.coerceAtMost(size.height))
            val paint = if (index == selected) selectedBar else bar
            val left = slot * index + (slot - barWidth) / 2
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    0f to paint.middle,
                    0.3f to paint.light,
                    0.65f to paint.middle,
                    1f to paint.shade,
                    startX = left,
                    endX = left + barWidth,
                ),
                topLeft = Offset(left, size.height - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2),
            )
        }
    }
}
