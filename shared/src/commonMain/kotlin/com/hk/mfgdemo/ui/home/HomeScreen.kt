package com.hk.mfgdemo.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Money
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.client_transfer
import com.hk.mfgdemo.resources.client_transfer_note
import com.hk.mfgdemo.resources.clients_title
import com.hk.mfgdemo.resources.deposit
import com.hk.mfgdemo.resources.home_chart
import com.hk.mfgdemo.resources.home_hide
import com.hk.mfgdemo.resources.home_pending
import com.hk.mfgdemo.resources.home_profit
import com.hk.mfgdemo.resources.home_show
import com.hk.mfgdemo.resources.home_total
import com.hk.mfgdemo.resources.ic_back
import com.hk.mfgdemo.resources.ic_bell
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.ic_down
import com.hk.mfgdemo.resources.ic_eye
import com.hk.mfgdemo.resources.ic_history
import com.hk.mfgdemo.resources.ic_market
import com.hk.mfgdemo.resources.ic_swap
import com.hk.mfgdemo.resources.ic_up
import com.hk.mfgdemo.resources.ic_wallet
import com.hk.mfgdemo.resources.internal_title
import com.hk.mfgdemo.resources.logo_dark
import com.hk.mfgdemo.resources.notify
import com.hk.mfgdemo.resources.notify_note
import com.hk.mfgdemo.resources.wallet_note
import com.hk.mfgdemo.resources.withdraw
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.DemoLabel
import com.hk.mfgdemo.ui.components.IconBadge
import com.hk.mfgdemo.ui.components.Skyline
import com.hk.mfgdemo.ui.components.animatedMinor
import com.hk.mfgdemo.ui.components.pressable
import com.hk.mfgdemo.ui.components.surface
import com.hk.mfgdemo.ui.format.format
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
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
    val total = accounts.total

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BalanceHeader(
            total = show(total.copy(minor = animatedMinor(total.minor))),
            profit = if (hidden) "••••" else ("+" + accounts.todayProfit.format()).leftToRight(),
            // Equal bars while hidden: their heights would give the balance away.
            bars = if (hidden) List(accounts.recentTotals.size + 1) { 1L } else (accounts.recentTotals + total).map { it.minor },
            hidden = hidden,
            onToggleHidden = { hidden = !hidden },
            actions = actions,
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (accounts.pendingCount > 0) PendingStrip(accounts.pendingCount, actions.openHistory)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AccountCard(
                    icon = Res.drawable.ic_market,
                    name = accounts.mt5.kind.label(),
                    note = accounts.mt5.number.orEmpty().leftToRight(),
                    balance = show(accounts.mt5.balance),
                    modifier = Modifier.weight(1f),
                )
                AccountCard(
                    icon = Res.drawable.ic_wallet,
                    name = accounts.wallet.kind.label(),
                    note = stringResource(Res.string.wallet_note),
                    balance = show(accounts.wallet.balance),
                    modifier = Modifier.weight(1f),
                )
            }
            ActionRow(Res.drawable.ic_swap, stringResource(Res.string.internal_title), actions.moveMoney)
            Text(
                text = stringResource(Res.string.clients_title),
                style = MaterialTheme.typography.titleMedium,
                color = MfgColors.Text,
                modifier = Modifier.padding(top = 8.dp).semantics { heading() },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile(
                    icon = Res.drawable.ic_client,
                    title = stringResource(Res.string.client_transfer),
                    note = stringResource(Res.string.client_transfer_note),
                    onClick = actions.payClient,
                    modifier = Modifier.weight(1f),
                )
                ActionTile(
                    icon = Res.drawable.ic_bell,
                    title = stringResource(Res.string.notify),
                    note = stringResource(Res.string.notify_note),
                    onClick = actions.writeNotice,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BalanceHeader(
    total: String,
    profit: String,
    bars: List<Long>,
    hidden: Boolean,
    onToggleHidden: () -> Unit,
    actions: HomeActions,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .background(MfgColors.Yellow, RoundedCornerShape(34.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(Res.drawable.logo_dark),
                contentDescription = "MFG Invest",
                modifier = Modifier.size(width = 66.dp, height = 57.dp),
            )
            DemoLabel(background = MfgColors.OnYellow, color = MfgColors.Yellow)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.home_total), style = MaterialTheme.typography.bodyLarge, color = MfgColors.OnYellow)
            IconButton(onClick = onToggleHidden, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_eye),
                    contentDescription = if (hidden) stringResource(Res.string.home_show) else stringResource(Res.string.home_hide),
                    tint = MfgColors.OnYellow,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(total, style = MaterialTheme.typography.displayLarge, color = MfgColors.OnYellow, maxLines = 1)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column {
                Text(stringResource(Res.string.home_profit), style = MaterialTheme.typography.labelMedium, color = MfgColors.OnYellow)
                Text(profit, style = MaterialTheme.typography.titleMedium, color = MfgColors.OnYellow)
            }
            // Time runs left to right on charts, in Arabic too, as on the trading platforms.
            Skyline(
                values = bars,
                description = stringResource(Res.string.home_chart),
                modifier = Modifier.weight(1f).height(64.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppButton(
                text = stringResource(Res.string.deposit),
                onClick = actions.deposit,
                icon = Res.drawable.ic_down,
                container = MfgColors.OnYellow,
                content = MfgColors.Yellow,
                modifier = Modifier.weight(1f),
            )
            AppButton(
                text = stringResource(Res.string.withdraw),
                onClick = actions.withdraw,
                icon = Res.drawable.ic_up,
                container = MfgColors.Yellow,
                content = MfgColors.OnYellow,
                border = BorderStroke(2.dp, MfgColors.OnYellow),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PendingStrip(count: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick)
            .background(MfgColors.PendingBackground, RoundedCornerShape(18.dp))
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp),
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
private fun AccountCard(icon: DrawableResource, name: String, note: String, balance: String, modifier: Modifier) {
    Column(modifier.surface().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, size = 40)
            Column {
                Text(name, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text, maxLines = 1)
                Text(note, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
            }
        }
        Text(balance, style = MaterialTheme.typography.headlineSmall, color = MfgColors.Text, maxLines = 1)
    }
}

@Composable
private fun ActionRow(icon: DrawableResource, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick)
            .surface()
            .heightIn(min = 64.dp)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MfgColors.Text,
            modifier = Modifier.weight(1f),
        )
        Chevron(MfgColors.TextMuted)
    }
}

@Composable
private fun ActionTile(icon: DrawableResource, title: String, note: String, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.pressable(onClick).surface().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconBadge(icon, size = 40)
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
            Text(note, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
    }
}

/** Points the way the language reads. The drawing itself points left. */
@Composable
private fun Chevron(color: Color) {
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f
    Icon(
        painter = painterResource(Res.drawable.ic_back),
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(18.dp).scale(scaleX = direction, scaleY = 1f),
    )
}
