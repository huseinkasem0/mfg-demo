package com.hk.mfgdemo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.ui.motion.prefersReducedMotion
import com.hk.mfgdemo.ui.motion.rememberReveal
import com.hk.mfgdemo.ui.theme.MfgColors

/**
 * The bars of the company logo, used as a chart. Heights start from zero, so they compare honestly.
 * The last bar is now, and it is drawn in [lastColor].
 */
@Composable
fun Skyline(
    values: List<Long>,
    modifier: Modifier = Modifier,
    color: Color = MfgColors.YellowDeep,
    lastColor: Color = MfgColors.OnYellow,
    description: String? = null,
) {
    val reveal = rememberReveal(900)
    val semantics = if (description == null) Modifier else Modifier.semantics { contentDescription = description }

    Canvas(modifier.then(semantics)) {
        if (values.isEmpty()) return@Canvas
        val highest = values.max().coerceAtLeast(1)
        val slot = size.width / values.size
        val barWidth = slot * 0.62f
        values.forEachIndexed { index, value ->
            // Each bar starts a little after the one before it.
            val delay = index.toFloat() / values.size * 0.5f
            val grown = ((reveal - delay) / 0.5f).coerceIn(0f, 1f)
            val height = size.height * (value.toFloat() / highest) * grown
            drawRoundRect(
                color = if (index == values.lastIndex) lastColor else color,
                topLeft = Offset(slot * index + (slot - barWidth) / 2, size.height - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 4),
            )
        }
    }
}

/** A small line of recent prices. It shows direction only, so it carries no scale. */
@Composable
fun Sparkline(values: List<Long>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val low = values.min()
        val range = (values.max() - low).coerceAtLeast(1).toFloat()
        val inset = 2.dp.toPx()
        fun point(index: Int) = Offset(
            x = inset + (size.width - inset * 2) * index / (values.size - 1),
            y = inset + (size.height - inset * 2) * (1 - (values[index] - low) / range),
        )
        val line = Path().apply {
            moveTo(point(0).x, point(0).y)
            for (index in 1..values.lastIndex) lineTo(point(index).x, point(index).y)
        }
        val area = Path().apply {
            addPath(line)
            lineTo(point(values.lastIndex).x, size.height)
            lineTo(point(0).x, size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0f))))
        drawPath(line, color, style = Stroke(1.8f.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color, 2.6f.dp.toPx(), point(values.lastIndex))
    }
}

/** Three logo bars that fill up with the weight of a news event. The label beside it says the same. */
@Composable
fun ImpactMeter(filled: Int, color: Color) {
    Canvas(Modifier.size(width = 16.dp, height = 14.dp)) {
        val slot = size.width / 3
        for (index in 0..2) {
            val height = size.height * (0.4f + 0.3f * index)
            drawRoundRect(
                color = if (index < filled) color else MfgColors.Divider,
                topLeft = Offset(slot * index, size.height - height),
                size = Size(slot * 0.7f, height),
                cornerRadius = CornerRadius(1.dp.toPx()),
            )
        }
    }
}

/** The tick that closes every request: the tile springs in, then the tick is drawn. */
@Composable
fun AnimatedCheck(modifier: Modifier = Modifier) {
    val still = prefersReducedMotion()
    val tile = remember { Animatable(if (still) 1f else 0.4f) }
    val tick = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) {
        tile.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    LaunchedEffect(Unit) { tick.animateTo(1f, tween(450, delayMillis = 180, easing = FastOutSlowInEasing)) }

    Canvas(modifier.size(104.dp).scale(tile.value)) {
        drawRoundRect(MfgColors.Yellow, cornerRadius = CornerRadius(size.width * 0.34f))
        val full = Path().apply {
            moveTo(size.width * 0.29f, size.height * 0.52f)
            lineTo(size.width * 0.44f, size.height * 0.67f)
            lineTo(size.width * 0.72f, size.height * 0.36f)
        }
        val measure = PathMeasure().apply { setPath(full, false) }
        val drawn = Path()
        measure.getSegment(0f, measure.length * tick.value, drawn, true)
        drawPath(drawn, MfgColors.OnYellow, style = Stroke(size.width * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Counts from the amount shown last to the new one. */
@Composable
fun animatedMinor(target: Long): Long {
    var shown by rememberSaveable { mutableStateOf(if (prefersReducedMotion()) target else 0L) }
    val progress = remember { Animatable(1f) }
    var from by remember { mutableStateOf(shown) }
    LaunchedEffect(target) {
        if (shown != target) {
            from = shown
            progress.snapTo(0f)
            progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
            shown = target
        }
    }
    return if (progress.value >= 1f) shown else from + ((target - from) * progress.value.toDouble()).toLong()
}
