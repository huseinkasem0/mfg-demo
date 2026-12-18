package com.hk.mfgdemo.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** The card used everywhere: a dark surface with a faint edge, so cards lift off the black. */
fun Modifier.surface(radius: Int = 22): Modifier = this
    .clip(RoundedCornerShape(radius.dp))
    .background(MfgColors.Card)
    .border(1.dp, MfgColors.CardEdge, RoundedCornerShape(radius.dp))

/** A button-like area that gives way slightly under the finger. */
@Composable
fun Modifier.pressable(onClick: () -> Unit): Modifier {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val size by animateFloatAsState(if (pressed) 0.96f else 1f, spring(stiffness = Spring.StiffnessMedium))
    return this
        .graphicsLayer {
            scaleX = size
            scaleY = size
        }
        .clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
fun IconBadge(
    icon: DrawableResource,
    tint: Color = MfgColors.Yellow,
    background: Color = MfgColors.YellowTint,
    size: Int = 46,
) {
    Box(
        modifier = Modifier.size(size.dp).background(background, RoundedCornerShape((size / 3).dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size((size / 2).dp))
    }
}
