package com.hk.mfgdemo.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.localization.AppLanguage
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.language_arabic
import com.hk.mfgdemo.resources.language_english
import com.hk.mfgdemo.resources.logout
import com.hk.mfgdemo.resources.look_day
import com.hk.mfgdemo.resources.look_night
import com.hk.mfgdemo.resources.nav_settings
import com.hk.mfgdemo.resources.profile_name
import com.hk.mfgdemo.resources.profile_note
import com.hk.mfgdemo.resources.reset_demo
import com.hk.mfgdemo.resources.reset_done
import com.hk.mfgdemo.resources.settings_language
import com.hk.mfgdemo.resources.settings_look
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.PageScaffold
import com.hk.mfgdemo.ui.components.SegmentedChoice
import com.hk.mfgdemo.ui.components.surface
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.theme.LocalLook
import com.hk.mfgdemo.ui.theme.Look
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onLookChange: (Look) -> Unit,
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
        LookPicker(selected = LocalLook.current, onSelect = onLookChange)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .surface()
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

@Composable
private fun LookPicker(selected: Look, onSelect: (Look) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(Res.string.settings_look),
            style = MaterialTheme.typography.titleMedium,
            color = MfgColors.Text,
            modifier = Modifier.semantics { heading() },
        )
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Look.entries.forEach { look ->
                val chosen = look == selected
                val edge by animateColorAsState(if (chosen) MfgColors.Text else MfgColors.Text.copy(alpha = 0f))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(208.dp)
                        .border(2.dp, edge, RoundedCornerShape(32.dp))
                        .padding(5.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .selectable(selected = chosen, role = Role.RadioButton, onClick = { onSelect(look) }),
                ) {
                    Image(
                        painter = painterResource(look.art),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.BottomCenter,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Text(
                        text = stringResource(if (look == Look.Day) Res.string.look_day else Res.string.look_night),
                        style = MaterialTheme.typography.labelLarge,
                        color = look.text,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}
