package com.hk.mfgdemo.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.ui.theme.MfgColors
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Sends money only after a deliberate slide, in the direction the language reads.
 * Screen readers get a normal button instead of the gesture.
 */
@Composable
fun SlideToConfirm(text: String, enabled: Boolean, onConfirm: () -> Unit, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var moved by remember { mutableFloatStateOf(0f) }
    var returning by remember { mutableStateOf<Job?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .background(MfgColors.Background, CircleShape)
            .clearAndSetSemantics {
                contentDescription = text
                role = Role.Button
                if (enabled) onClick { onConfirm(); true } else disabled()
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val thumb = 56.dp
        val edge = 6.dp
        val travel = with(LocalDensity.current) { (maxWidth - thumb - edge * 2).toPx() }
        val done = (moved / travel).coerceIn(0f, 1f)

        // The yellow trail grows behind the thumb.
        Box(
            Modifier
                .padding(edge)
                .width(thumb + (maxWidth - thumb - edge * 2) * done)
                .height(thumb)
                .background(if (enabled) MfgColors.Yellow else MfgColors.Chip, CircleShape),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) MfgColors.Text else MfgColors.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 72.dp).graphicsLayer { alpha = 1f - done * 2 },
        )
        Box(
            modifier = Modifier
                .padding(edge)
                .offset { IntOffset(moved.roundToInt(), 0) }
                .size(thumb)
                .draggable(
                    orientation = Orientation.Horizontal,
                    enabled = enabled,
                    reverseDirection = rtl,
                    state = rememberDraggableState { delta -> moved = (moved + delta).coerceIn(0f, travel) },
                    onDragStarted = { returning?.cancel() },
                    onDragStopped = {
                        // Confirm at once, not after an animation: a cancelled animation must never lose a request.
                        val confirmed = moved > travel * 0.85f
                        if (confirmed) {
                            moved = travel
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirm()
                        }
                        returning = scope.launch {
                            // Still here after a while means it was not accepted, so let the person try again.
                            if (confirmed) delay(2_000)
                            animate(moved, 0f, animationSpec = spring(dampingRatio = 0.8f)) { value, _ -> moved = value }
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Chevron(if (enabled) MfgColors.OnYellow else MfgColors.TextMuted, size = 24)
        }
    }
}
