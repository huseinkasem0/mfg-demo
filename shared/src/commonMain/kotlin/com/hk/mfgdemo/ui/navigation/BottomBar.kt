package com.hk.mfgdemo.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.ic_history
import com.hk.mfgdemo.resources.ic_history_fill
import com.hk.mfgdemo.resources.ic_home
import com.hk.mfgdemo.resources.ic_home_fill
import com.hk.mfgdemo.resources.ic_market
import com.hk.mfgdemo.resources.ic_market_fill
import com.hk.mfgdemo.resources.ic_settings
import com.hk.mfgdemo.resources.ic_settings_fill
import com.hk.mfgdemo.resources.nav_history
import com.hk.mfgdemo.resources.nav_home
import com.hk.mfgdemo.resources.nav_market
import com.hk.mfgdemo.resources.nav_settings
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class Tab(val route: String, val label: StringResource, val icon: DrawableResource, val openIcon: DrawableResource) {
    Home("home", Res.string.nav_home, Res.drawable.ic_home, Res.drawable.ic_home_fill),
    Market("market", Res.string.nav_market, Res.drawable.ic_market, Res.drawable.ic_market_fill),
    History("history", Res.string.nav_history, Res.drawable.ic_history, Res.drawable.ic_history_fill),
    Settings("settings", Res.string.nav_settings, Res.drawable.ic_settings, Res.drawable.ic_settings_fill),
}

fun NavHostController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(Tab.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Room that a main page leaves at its end, so the last row is not under the bar. */
val BottomBarSpace = 120.dp

/** Shown on the four main pages only. The open page shows its name, the others only their icon. */
@Composable
fun BottomBar(navController: NavHostController, modifier: Modifier = Modifier) {
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    if (Tab.entries.none { it.route == currentRoute }) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(MfgColors.Background.copy(alpha = 0f), MfgColors.Background)))
            .navigationBarsPadding()
            .padding(top = 28.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .background(MfgColors.Chip, CircleShape)
                .padding(6.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Tab.entries.forEach { tab ->
                TabItem(tab, selected = tab.route == currentRoute, onClick = { navController.openTab(tab) })
            }
        }
    }
}

@Composable
private fun TabItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val fill by animateColorAsState(if (selected) MfgColors.Yellow else MfgColors.Yellow.copy(alpha = 0f))
    val color by animateColorAsState(if (selected) MfgColors.OnYellow else MfgColors.TextMuted)
    val label = stringResource(tab.label)

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(fill)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .animateContentSize(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
            .heightIn(min = 52.dp)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(if (selected) tab.openIcon else tab.icon),
            contentDescription = if (selected) null else label,
            tint = color,
            modifier = Modifier.size(23.dp),
        )
        if (selected) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = color, maxLines = 1)
        }
    }
}
