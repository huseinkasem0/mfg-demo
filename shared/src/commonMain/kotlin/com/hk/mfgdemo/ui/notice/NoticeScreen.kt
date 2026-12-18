package com.hk.mfgdemo.ui.notice

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.logo_dark
import com.hk.mfgdemo.resources.notify
import com.hk.mfgdemo.resources.notify_body
import com.hk.mfgdemo.resources.notify_demo
import com.hk.mfgdemo.resources.notify_done
import com.hk.mfgdemo.resources.notify_send
import com.hk.mfgdemo.resources.notify_subject
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.FormPage
import com.hk.mfgdemo.ui.components.LabelledField
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Lets an agent write to all clients. In the demo it only shows how the notice will look. */
@Composable
fun NoticeScreen(clientCount: Int, onBack: () -> Unit) {
    var subject by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var shown by rememberSaveable { mutableStateOf(false) }

    FormPage(
        title = stringResource(Res.string.notify),
        onBack = onBack,
        footer = {
            AppButton(
                text = stringResource(Res.string.notify_send, clientCount.toString()),
                onClick = { shown = true },
                enabled = !shown && subject.isNotBlank() && body.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        LabelledField(
            label = stringResource(Res.string.notify_subject),
            value = subject,
            onValueChange = { subject = it.take(60); shown = false },
            followTextDirection = true,
        )
        LabelledField(
            label = stringResource(Res.string.notify_body),
            value = body,
            onValueChange = { body = it.take(240); shown = false },
            followTextDirection = true,
            singleLine = false,
        )
        if (shown) {
            Text(stringResource(Res.string.notify_done), style = MaterialTheme.typography.titleMedium, color = MfgColors.Text)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MfgColors.Text, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(44.dp).background(MfgColors.Yellow, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(painterResource(Res.drawable.logo_dark), contentDescription = null, modifier = Modifier.size(32.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(subject, style = MaterialTheme.typography.labelLarge, color = MfgColors.OnYellow)
                    Text(body, style = MaterialTheme.typography.bodyLarge, color = MfgColors.OnYellow)
                }
            }
            Text(stringResource(Res.string.notify_demo), style = MaterialTheme.typography.labelMedium, color = MfgColors.Pending)
        }
    }
}
