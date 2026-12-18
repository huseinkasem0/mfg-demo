package com.hk.mfgdemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.ui.theme.MfgColors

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
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            decorationBox = { field ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text("0", style = MaterialTheme.typography.displayLarge, color = MfgColors.TextMuted)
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
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            decorationBox = { field ->
                FieldDirection(followTextDirection) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MfgColors.Card, RoundedCornerShape(16.dp))
                            .border(1.dp, MfgColors.FieldBorder, RoundedCornerShape(16.dp))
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
