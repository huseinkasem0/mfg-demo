package com.hk.mfgdemo.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.ic_history
import com.hk.mfgdemo.resources.ic_home
import com.hk.mfgdemo.resources.ic_market
import com.hk.mfgdemo.resources.ic_settings
import com.hk.mfgdemo.resources.nav_history
import com.hk.mfgdemo.resources.nav_home
import com.hk.mfgdemo.resources.nav_market
import com.hk.mfgdemo.resources.nav_settings
import com.hk.mfgdemo.ui.components.surface
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class Tab(val route: String, val label: StringResource, val icon: DrawableResource) {
    Home("home", Res.string.nav_home, Res.drawable.ic_home),
    Market("market", Res.string.nav_market, Res.drawable.ic_market),
    History("history", Res.string.nav_history, Res.drawable.ic_history),
    Settings("settings", Res.string.nav_settings, Res.drawable.ic_settings),
}

fun NavHostController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(Tab.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Shown on the four main pages only. */
@Composable
fun BottomBar(navController: NavHostController) {
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    if (Tab.entries.none { it.route == currentRoute }) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .surface(radius = 28)
            .selectableGroup(),
    ) {
        Tab.entries.forEach { tab ->
            TabItem(
                tab = tab,
                selected = tab.route == currentRoute,
                onClick = { navController.openTab(tab) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TabItem(tab: Tab, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val pill by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
    val iconColor by animateColorAsState(if (selected) MfgColors.OnYellow else MfgColors.TextMuted)

    Column(
        modifier = modifier
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .heightIn(min = 70.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(width = 56.dp, height = 32.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = 0.5f + 0.5f * pill
                        alpha = pill.coerceIn(0f, 1f)
                    }
                    .background(MfgColors.Yellow, RoundedCornerShape(16.dp)),
            )
            // The label below says the same thing, so the icon stays silent for screen readers.
            Icon(
                painter = painterResource(tab.icon),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = stringResource(tab.label),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MfgColors.Text else MfgColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
