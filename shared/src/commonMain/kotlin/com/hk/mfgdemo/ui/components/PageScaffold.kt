package com.hk.mfgdemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.demo_label
import com.hk.mfgdemo.ui.motion.StatusBarIcons
import com.hk.mfgdemo.ui.navigation.BottomBarSpace
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.stringResource

/** A page with its title, the demo label and scrolling content. */
@Composable
fun PageScaffold(title: String, content: @Composable ColumnScope.() -> Unit) {
    StatusBarIcons(dark = false)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = BottomBarSpace),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MfgColors.Text,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            DemoLabel(background = MfgColors.Card, color = MfgColors.Pending)
        }
        content()
    }
}

/** Says the numbers are not real. Keep it on every page while the app runs on fake data. */
@Composable
fun DemoLabel(background: Color, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.demo_label),
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .background(background, CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

@Composable
fun EmptyMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MfgColors.TextMuted,
    )
}
