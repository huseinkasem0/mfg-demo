package com.hk.mfgdemo.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Money
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.action_client
import com.hk.mfgdemo.resources.action_move
import com.hk.mfgdemo.resources.action_notice
import com.hk.mfgdemo.resources.card_mt5
import com.hk.mfgdemo.resources.card_wallet
import com.hk.mfgdemo.resources.days_ago
import com.hk.mfgdemo.resources.deposit
import com.hk.mfgdemo.resources.home_accounts
import com.hk.mfgdemo.resources.home_chart
import com.hk.mfgdemo.resources.home_hide
import com.hk.mfgdemo.resources.home_pending
import com.hk.mfgdemo.resources.home_profit
import com.hk.mfgdemo.resources.home_recent
import com.hk.mfgdemo.resources.home_show
import com.hk.mfgdemo.resources.home_total
import com.hk.mfgdemo.resources.ic_bell
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.ic_down
import com.hk.mfgdemo.resources.ic_eye
import com.hk.mfgdemo.resources.ic_eye_off
import com.hk.mfgdemo.resources.ic_history
import com.hk.mfgdemo.resources.ic_swap
import com.hk.mfgdemo.resources.ic_up
import com.hk.mfgdemo.resources.see_all
import com.hk.mfgdemo.resources.wallet_note
import com.hk.mfgdemo.resources.withdraw
import com.hk.mfgdemo.ui.components.BalanceBars
import com.hk.mfgdemo.ui.components.BigAmount
import com.hk.mfgdemo.ui.components.Chevron
import com.hk.mfgdemo.ui.components.DemoLabel
import com.hk.mfgdemo.ui.components.IconBadge
import com.hk.mfgdemo.ui.components.animatedMinor
import com.hk.mfgdemo.ui.components.pressable
import com.hk.mfgdemo.ui.format.format
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.history.TransactionRow
import com.hk.mfgdemo.ui.motion.StatusBarIcons
import com.hk.mfgdemo.ui.navigation.BottomBarSpace
import com.hk.mfgdemo.ui.theme.LocalLook
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

class HomeActions(
    val deposit: () -> Unit,
    val withdraw: () -> Unit,
    val moveMoney: () -> Unit,
    val openHistory: () -> Unit,
    val payClient: () -> Unit,
    val writeNotice: () -> Unit,
)

@Composable
fun HomeScreen(accounts: AccountsState, actions: HomeActions) {
    var hidden by rememberSaveable { mutableStateOf(false) }
    val show: (Money) -> String = { if (hidden) "••••••" else it.format().leftToRight() }
    val scroll = rememberScrollState()
    val headerEnd = with(LocalDensity.current) { 380.dp.roundToPx() }
    val darkIcons by remember { derivedStateOf { scroll.value < headerEnd } }
    val look = LocalLook.current
    StatusBarIcons(dark = darkIcons && look.darkStatusIcons)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            BalanceHeader(accounts, hidden, onToggleHidden = { hidden = !hidden }, scroll = scroll)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // The black sheet rides up over the yellow.
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val overlap = 36.dp.roundToPx()
                        layout(placeable.width, placeable.height - overlap) { placeable.place(0, -overlap) }
                    }
                    .background(MfgColors.Background, RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                    .navigationBarsPadding()
                    .padding(top = 26.dp, bottom = BottomBarSpace),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                RoundActions(actions)
                if (accounts.pendingCount > 0) PendingStrip(accounts.pendingCount, actions.openHistory)
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(stringResource(Res.string.home_accounts), Modifier.padding(horizontal = 4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccountCard(Res.drawable.card_mt5, accounts.mt5.kind.label(), accounts.mt5.number.orEmpty().leftToRight(), show(accounts.mt5.balance), actions.moveMoney)
                        AccountCard(Res.drawable.card_wallet, accounts.wallet.kind.label(), stringResource(Res.string.wallet_note), show(accounts.wallet.balance), actions.withdraw)
                    }
                }
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle(stringResource(Res.string.home_recent), Modifier.weight(1f))
                        TextButton(onClick = actions.openHistory) {
                            Text(stringResource(Res.string.see_all), style = MaterialTheme.typography.labelLarge, color = MfgColors.Yellow)
                        }
                    }
                    accounts.transactions.take(4).forEach {
                        TransactionRow(it, open = false, onClick = actions.openHistory, amountHidden = hidden)
                    }
                }
            }
        }
        // Keeps the clock and the battery readable while the page slides under them.
        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .drawBehind { if (scroll.value > 0) drawRect(if (darkIcons) look.ground else MfgColors.Background) },
        )
    }
}

@Composable
private fun BalanceHeader(accounts: AccountsState, hidden: Boolean, onToggleHidden: () -> Unit, scroll: ScrollState) {
    val look = LocalLook.current
    val totals = accounts.recentTotals + accounts.total
    var picked by remember { mutableStateOf(-1) }
    val selected = if (picked in totals.indices) picked else totals.lastIndex
    val daysAgo = totals.lastIndex - selected
    val shown = if (daysAgo == 0) accounts.total.copy(minor = animatedMinor(accounts.total.minor)) else totals[selected]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            // The header moves slower than the sheet, so the two read as layers.
            .graphicsLayer { translationY = scroll.value * 0.35f }
            .drawBehind {
                drawRect(look.ground)
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(look.glow, look.ground.copy(alpha = 0f)),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.95f,
                    ),
                )
            }
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(look.logo),
                contentDescription = "MFG Invest",
                modifier = Modifier.size(width = 60.dp, height = 52.dp),
            )
            Spacer(Modifier.weight(1f))
            DemoLabel(background = MfgColors.OnYellow, color = MfgColors.Yellow)
            IconButton(onClick = onToggleHidden, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(if (hidden) Res.drawable.ic_eye_off else Res.drawable.ic_eye),
                    contentDescription = if (hidden) stringResource(Res.string.home_show) else stringResource(Res.string.home_hide),
                    tint = look.text,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Text(
            text = if (daysAgo == 0) stringResource(Res.string.home_total) else pluralStringResource(Res.plurals.days_ago, daysAgo, daysAgo),
            style = MaterialTheme.typography.bodyLarge,
            color = look.text,
            modifier = Modifier.padding(top = 14.dp),
        )
        BigAmount(if (hidden) null else shown, look.text)
        Row(
            modifier = Modifier.background(MfgColors.OnYellow, CircleShape).padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(Res.string.home_profit), style = MaterialTheme.typography.labelMedium, color = MfgColors.Text)
            Text(
                text = if (hidden) "••••" else ("+" + accounts.todayProfit.format()).leftToRight(),
                style = MaterialTheme.typography.labelMedium,
                color = MfgColors.Profit,
            )
        }
        // Time runs left to right on charts, in Arabic too, as on the trading platforms.
        BalanceBars(
            // Equal bars while hidden: their heights would give the balance away.
            values = if (hidden) totals.map { 1L } else totals.map { it.minor },
            selected = selected,
            onSelect = { picked = if (it == totals.lastIndex) -1 else it },
            description = stringResource(Res.string.home_chart),
            bar = look.bar,
            selectedBar = look.todayBar,
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp).height(112.dp),
        )
    }
}

@Composable
private fun RoundActions(actions: HomeActions) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        RoundAction(Res.drawable.ic_down, stringResource(Res.string.deposit), actions.deposit, main = true)
        RoundAction(Res.drawable.ic_up, stringResource(Res.string.withdraw), actions.withdraw)
        RoundAction(Res.drawable.ic_swap, stringResource(Res.string.action_move), actions.moveMoney)
        RoundAction(Res.drawable.ic_client, stringResource(Res.string.action_client), actions.payClient)
        RoundAction(Res.drawable.ic_bell, stringResource(Res.string.action_notice), actions.writeNotice)
    }
}

@Composable
private fun RowScope.RoundAction(icon: DrawableResource, label: String, onClick: () -> Unit, main: Boolean = false) {
    Column(
        modifier = Modifier.weight(1f).pressable(onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconBadge(
            icon = icon,
            tint = if (main) MfgColors.OnYellow else MfgColors.Text,
            background = if (main) MfgColors.Yellow else MfgColors.Chip,
            size = 58,
        )
        Text(label, style = MaterialTheme.typography.labelMedium, color = MfgColors.Text, maxLines = 1)
    }
}

@Composable
private fun PendingStrip(count: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .pressable(onClick)
            .background(MfgColors.PendingBackground, CircleShape)
            .heightIn(min = 54.dp)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_history), contentDescription = null, tint = MfgColors.Pending, modifier = Modifier.size(22.dp))
        Text(
            text = stringResource(Res.string.home_pending, count.toString()),
            style = MaterialTheme.typography.labelLarge,
            color = MfgColors.Pending,
            modifier = Modifier.weight(1f),
        )
        Chevron(MfgColors.Pending)
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MfgColors.Text, modifier = modifier.semantics { heading() })
}

/** An account as a card of its own, with its picture along the bottom. */
@Composable
private fun RowScope.AccountCard(art: DrawableResource, name: String, note: String, balance: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .pressable(onClick)
            .height(212.dp)
            .clip(RoundedCornerShape(28.dp)),
    ) {
        Image(
            painter = painterResource(art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize(),
        )
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(name, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
            Text(balance, style = MaterialTheme.typography.headlineSmall, color = MfgColors.Text, maxLines = 1)
            Text(note, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted, maxLines = 1)
        }
    }
}
