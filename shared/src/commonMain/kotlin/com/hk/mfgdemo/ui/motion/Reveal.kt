package com.hk.mfgdemo.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** Android already shortens animations when the person asks for less motion. iOS has to be asked. */
expect fun prefersReducedMotion(): Boolean

/** Runs from 0 to 1 the first time a screen is shown, and stays at 1 when the person comes back to it. */
@Composable
fun rememberReveal(durationMillis: Int = 800): Float {
    var played by rememberSaveable { mutableStateOf(prefersReducedMotion()) }
    val progress = remember { Animatable(if (played) 1f else 0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
        played = true
    }
    return progress.value
}
