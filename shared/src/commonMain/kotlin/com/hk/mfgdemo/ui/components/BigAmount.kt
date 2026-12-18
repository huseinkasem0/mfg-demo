package com.hk.mfgdemo.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import com.hk.mfgdemo.domain.model.Money
import com.hk.mfgdemo.ui.format.format

/** The one huge number on a screen. Cents are smaller, and long amounts shrink to fit. Null hides it. */
@Composable
fun BigAmount(amount: Money?, color: Color, modifier: Modifier = Modifier) {
    val text = amount?.format() ?: "••••••"
    val style = MaterialTheme.typography.displayLarge
    val scale = when {
        text.length <= 9 -> 1f
        text.length <= 11 -> 0.84f
        else -> 0.66f
    }
    val whole = text.substringBefore('.')
    val cents = text.substring(whole.length)

    Text(
        text = buildAnnotatedString {
            append(whole)
            withStyle(SpanStyle(fontSize = style.fontSize * scale * 0.5f, color = color.copy(alpha = 0.72f))) { append(cents) }
        },
        style = style.copy(fontSize = style.fontSize * scale, textDirection = TextDirection.Ltr),
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}
