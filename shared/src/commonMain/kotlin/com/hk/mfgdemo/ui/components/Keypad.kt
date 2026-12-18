package com.hk.mfgdemo.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.domain.model.DELETE_KEY
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.ic_delete
import com.hk.mfgdemo.resources.key_delete
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The app's own number pad. Digits sit straight on the page, and each press gives a small tap back. */
@Composable
fun Keypad(onKey: (Char) -> Unit, onClear: () -> Unit, keyHeight: Dp, modifier: Modifier = Modifier) {
    // A phone pad reads left to right in every language.
    ForceLeftToRight {
        Column(modifier.fillMaxWidth()) {
            listOf("123", "456", "789", ".0$DELETE_KEY").forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { key -> Key(key, onKey, onClear, Modifier.weight(1f).height(keyHeight)) }
                }
            }
        }
    }
}

@Composable
private fun Key(key: Char, onKey: (Char) -> Unit, onClear: () -> Unit, modifier: Modifier) {
    val haptics = LocalHapticFeedback.current
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val glow by animateFloatAsState(if (pressed) 1f else 0f, spring(stiffness = Spring.StiffnessMedium))
    val deleteLabel = stringResource(Res.string.key_delete)
    val press = {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onKey(key)
    }

    Box(
        modifier = modifier
            .combinedClickable(
                interactionSource = interactions,
                indication = null,
                role = Role.Button,
                onLongClick = if (key == DELETE_KEY) onClear else null,
                onClick = press,
            )
            .drawBehind { drawCircle(MfgColors.Chip.copy(alpha = glow), radius = size.minDimension / 2 * (0.7f + 0.3f * glow)) },
        contentAlignment = Alignment.Center,
    ) {
        if (key == DELETE_KEY) {
            Icon(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = deleteLabel,
                tint = MfgColors.Text,
                modifier = Modifier.size(28.dp),
            )
        } else {
            Text(key.toString(), style = MaterialTheme.typography.headlineMedium, color = MfgColors.Text)
        }
    }
}
