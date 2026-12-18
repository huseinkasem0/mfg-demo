package com.hk.mfgdemo.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.deposit
import com.hk.mfgdemo.resources.client_transfer
import com.hk.mfgdemo.resources.client_transfer_note
import com.hk.mfgdemo.resources.clients_title
import com.hk.mfgdemo.resources.home_hide
import com.hk.mfgdemo.resources.home_pending
import com.hk.mfgdemo.resources.home_profit
import com.hk.mfgdemo.resources.home_show
import com.hk.mfgdemo.resources.home_total
import com.hk.mfgdemo.resources.ic_bell
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.ic_down
import com.hk.mfgdemo.resources.ic_eye
import com.hk.mfgdemo.resources.ic_history
import com.hk.mfgdemo.resources.ic_swap
import com.hk.mfgdemo.resources.ic_up
import com.hk.mfgdemo.resources.internal_title
import com.hk.mfgdemo.resources.logo_dark
import com.hk.mfgdemo.resources.notify
import com.hk.mfgdemo.resources.notify_note
import com.hk.mfgdemo.resources.wallet_note
import com.hk.mfgdemo.resources.withdraw
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.DemoLabel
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
    val show: (String) -> String = { if (hidden) "••••••" else it.leftToRight() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BalanceHeader(
            total = show(accounts.total.format()),
            profit = show("+" + accounts.todayProfit.format()),
            hidden = hidden,
            onToggleHidden = { hidden = !hidden },
            actions = actions,
        )
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.fillMaxWidth().background(MfgColors.Card, RoundedCornerShape(20.dp))) {
                AccountRow(accounts.mt5.kind.label(), accounts.mt5.number.orEmpty(), show(accounts.mt5.balance.format()))
                AccountRow(accounts.wallet.kind.label(), stringResource(Res.string.wallet_note), show(accounts.wallet.balance.format()))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(role = Role.Button, onClick = actions.moveMoney)
                        .heightIn(min = 52.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(Res.drawable.ic_swap), contentDescription = null, tint = MfgColors.Yellow, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.internal_title), style = MaterialTheme.typography.labelLarge, color = MfgColors.Yellow)
                }
            }
            if (accounts.pendingCount > 0) {
                AppButton(
                    text = stringResource(Res.string.home_pending, accounts.pendingCount.toString()),
                    onClick = actions.openHistory,
                    icon = Res.drawable.ic_history,
                    container = MfgColors.PendingBackground,
                    content = MfgColors.Pending,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(stringResource(Res.string.clients_title), style = MaterialTheme.typography.titleMedium, color = MfgColors.Text)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AgentTile(
                    icon = Res.drawable.ic_client,
                    title = stringResource(Res.string.client_transfer),
                    note = stringResource(Res.string.client_transfer_note),
                    onClick = actions.payClient,
                    modifier = Modifier.weight(1f),
                )
                AgentTile(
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
    hidden: Boolean,
    onToggleHidden: () -> Unit,
    actions: HomeActions,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MfgColors.Yellow, RoundedCornerShape(30.dp))
            .padding(20.dp),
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
        Text(total, style = MaterialTheme.typography.displayLarge, color = MfgColors.OnYellow)
        Row(
            modifier = Modifier
                .padding(vertical = 6.dp)
                .background(MfgColors.OnYellow, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(Res.string.home_profit), style = MaterialTheme.typography.labelMedium, color = MfgColors.Text)
            Text(profit, style = MaterialTheme.typography.labelMedium, color = MfgColors.Profit)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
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
private fun AgentTile(icon: DrawableResource, title: String, note: String, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MfgColors.Card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = MfgColors.Yellow, modifier = Modifier.size(26.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
            Text(note, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
    }
}

@Composable
private fun AccountRow(name: String, note: String, balance: String) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
            Text(note, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
        Text(balance, style = MaterialTheme.typography.titleMedium, color = MfgColors.Text)
    }
}
