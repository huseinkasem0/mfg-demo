package com.hk.mfgdemo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.localization.AppLanguage
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.language_arabic
import com.hk.mfgdemo.resources.language_english
import com.hk.mfgdemo.resources.logout
import com.hk.mfgdemo.resources.nav_settings
import com.hk.mfgdemo.resources.profile_name
import com.hk.mfgdemo.resources.profile_note
import com.hk.mfgdemo.resources.reset_demo
import com.hk.mfgdemo.resources.reset_done
import com.hk.mfgdemo.resources.settings_language
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.PageScaffold
import com.hk.mfgdemo.ui.components.SegmentedChoice
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onResetDemo: () -> Unit,
    onSignOut: () -> Unit,
) {
    var resetDone by remember { mutableStateOf(false) }

    PageScaffold(title = stringResource(Res.string.nav_settings)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MfgColors.Yellow, RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(52.dp).background(MfgColors.OnYellow, RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(Res.drawable.ic_client), contentDescription = null, tint = MfgColors.Yellow, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(Res.string.profile_name), style = MaterialTheme.typography.titleMedium, color = MfgColors.OnYellow)
                Text(stringResource(Res.string.profile_note), style = MaterialTheme.typography.labelMedium, color = MfgColors.OnYellow)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MfgColors.Card, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.settings_language),
                style = MaterialTheme.typography.bodyLarge,
                color = MfgColors.Text,
                modifier = Modifier.weight(1f),
            )
            SegmentedChoice(
                options = AppLanguage.entries,
                selected = language,
                label = {
                    when (it) {
                        AppLanguage.Arabic -> stringResource(Res.string.language_arabic)
                        AppLanguage.English -> stringResource(Res.string.language_english)
                    }
                },
                onSelect = onLanguageChange,
                container = MfgColors.Background,
            )
        }
        AppButton(
            text = stringResource(if (resetDone) Res.string.reset_done else Res.string.reset_demo),
            onClick = {
                onResetDemo()
                resetDone = true
            },
            enabled = !resetDone,
            container = MfgColors.Card,
            content = MfgColors.Text,
            modifier = Modifier.fillMaxWidth(),
        )
        AppButton(
            text = stringResource(Res.string.logout),
            onClick = onSignOut,
            container = MfgColors.Card,
            content = MfgColors.Error,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
