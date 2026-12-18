package com.hk.mfgdemo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.theme.MfgColors

/** Shows "$" before the digits without making it part of what is typed. */
private object DollarSign : VisualTransformation {
    private val shiftByOne = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int = offset + 1
        override fun transformedToOriginal(offset: Int): Int = (offset - 1).coerceAtLeast(0)
    }

    override fun filter(text: AnnotatedString): TransformedText =
        if (text.isEmpty()) TransformedText(text, OffsetMapping.Identity)
        else TransformedText(AnnotatedString("$" + text.text), shiftByOne)
}

/** The big centred amount. Digits always read left to right. */
@Composable
fun AmountField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MfgColors.TextMuted)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.displayLarge.copy(
                color = MfgColors.Text,
                textAlign = TextAlign.Center,
                textDirection = TextDirection.Ltr,
            ),
            cursorBrush = SolidColor(MfgColors.Yellow),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            visualTransformation = DollarSign,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            decorationBox = { field ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text("$0".leftToRight(), style = MaterialTheme.typography.displayLarge, color = MfgColors.TextMuted)
                    }
                    field()
                }
            },
        )
    }
}

/**
 * A labelled field. Numbers, emails and passwords always read left to right.
 * Set [followTextDirection] for names and messages, which follow the language typed.
 */
@Composable
fun LabelledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    followTextDirection: Boolean = false,
    singleLine: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val edge by animateColorAsState(if (focused) MfgColors.Yellow else MfgColors.FieldBorder)

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MfgColors.TextMuted)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = MaterialTheme.typography.titleMedium.copy(
                color = MfgColors.Text,
                textDirection = if (followTextDirection) TextDirection.Content else TextDirection.Ltr,
                textAlign = if (followTextDirection) TextAlign.Start else TextAlign.Left,
            ),
            cursorBrush = SolidColor(MfgColors.Yellow),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            interactionSource = interactions,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            decorationBox = { field ->
                FieldDirection(followTextDirection) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MfgColors.Card, RoundedCornerShape(16.dp))
                            .border(if (focused) 2.dp else 1.dp, edge, RoundedCornerShape(16.dp))
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (prefix != null) {
                            Text(prefix, style = MaterialTheme.typography.titleMedium, color = MfgColors.TextMuted)
                        }
                        Box(Modifier.weight(1f)) { field() }
                    }
                }
            },
        )
    }
}

@Composable
private fun FieldDirection(followTextDirection: Boolean, content: @Composable () -> Unit) {
    if (followTextDirection) content() else ForceLeftToRight(content)
}
