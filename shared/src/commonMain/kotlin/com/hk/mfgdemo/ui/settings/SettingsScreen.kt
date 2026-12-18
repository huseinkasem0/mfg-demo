package com.hk.mfgdemo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.localization.AppLanguage
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.language_arabic
import com.hk.mfgdemo.resources.language_english
import com.hk.mfgdemo.resources.logout
import com.hk.mfgdemo.resources.nav_settings
import com.hk.mfgdemo.resources.settings_language
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.PageScaffold
import com.hk.mfgdemo.ui.components.SegmentedChoice
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(language: AppLanguage, onLanguageChange: (AppLanguage) -> Unit, onSignOut: () -> Unit) {
    PageScaffold(title = stringResource(Res.string.nav_settings)) {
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
            )
        }
        AppButton(
            text = stringResource(Res.string.logout),
            onClick = onSignOut,
            container = MfgColors.Card,
            content = MfgColors.Error,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
