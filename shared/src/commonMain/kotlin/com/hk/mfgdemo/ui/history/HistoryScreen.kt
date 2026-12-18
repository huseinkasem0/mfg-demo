package com.hk.mfgdemo.ui.history

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Transaction
import com.hk.mfgdemo.domain.model.TransactionDay
import com.hk.mfgdemo.domain.model.TransactionFilter
import com.hk.mfgdemo.domain.model.TransactionStatus
import com.hk.mfgdemo.domain.model.TransactionType
import com.hk.mfgdemo.domain.model.filtered
import com.hk.mfgdemo.domain.model.other
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.all
import com.hk.mfgdemo.resources.deposit
import com.hk.mfgdemo.resources.filter_pending
import com.hk.mfgdemo.resources.filter_transfer
import com.hk.mfgdemo.resources.history_none
import com.hk.mfgdemo.resources.history_search
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.ic_down
import com.hk.mfgdemo.resources.ic_swap
import com.hk.mfgdemo.resources.ic_up
import com.hk.mfgdemo.resources.nav_history
import com.hk.mfgdemo.resources.tx_account
import com.hk.mfgdemo.resources.tx_number
import com.hk.mfgdemo.resources.withdraw
import com.hk.mfgdemo.ui.components.EmptyMessage
import com.hk.mfgdemo.ui.components.FilterChips
import com.hk.mfgdemo.ui.components.IconBadge
import com.hk.mfgdemo.ui.components.LabelledField
import com.hk.mfgdemo.ui.components.PageScaffold
import com.hk.mfgdemo.ui.components.surface
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.format.signedAmount
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistoryScreen(accounts: AccountsState) {
    var query by rememberSaveable { mutableStateOf("") }
    var filterName by rememberSaveable { mutableStateOf(TransactionFilter.All.name) }
    var openId by rememberSaveable { mutableStateOf("") }
    val filter = TransactionFilter.valueOf(filterName)
    val transactions = accounts.transactions.filtered(filter, query)

    PageScaffold(title = stringResource(Res.string.nav_history)) {
        LabelledField(
            label = stringResource(Res.string.history_search),
            value = query,
            onValueChange = { query = it },
            followTextDirection = true,
        )
        FilterChips(
            options = TransactionFilter.entries,
            selected = filter,
            label = { stringResource(it.title()) },
            onSelect = { filterName = it.name },
        )
        if (transactions.isEmpty()) {
            EmptyMessage(stringResource(Res.string.history_none))
        }
        // "Just now" belongs to today.
        transactions.groupBy { it.day == TransactionDay.Yesterday }.forEach { (yesterday, ofDay) ->
            Text(
                text = (if (yesterday) TransactionDay.Yesterday else TransactionDay.Today).label(),
                style = MaterialTheme.typography.labelLarge,
                color = MfgColors.TextMuted,
                modifier = Modifier.semantics { heading() },
            )
            Column(Modifier.fillMaxWidth().surface()) {
                ofDay.forEachIndexed { index, transaction ->
                    if (index > 0) HorizontalDivider(Modifier.padding(start = 74.dp), color = MfgColors.CardEdge)
                    TransactionRow(
                        transaction = transaction,
                        open = transaction.id == openId,
                        onClick = { openId = if (openId == transaction.id) "" else transaction.id },
                    )
                }
            }
        }
    }
}

private fun TransactionFilter.title(): StringResource = when (this) {
    TransactionFilter.All -> Res.string.all
    TransactionFilter.Pending -> Res.string.filter_pending
    TransactionFilter.Deposits -> Res.string.deposit
    TransactionFilter.Withdrawals -> Res.string.withdraw
    TransactionFilter.Transfers -> Res.string.filter_transfer
}

@Composable
private fun TransactionRow(transaction: Transaction, open: Boolean, onClick: () -> Unit) {
    val incoming = transaction.type == TransactionType.Deposit
    val pending = transaction.status == TransactionStatus.Pending

    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).animateContentSize().padding(horizontal = 14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (transaction.type) {
                TransactionType.Deposit -> IconBadge(Res.drawable.ic_down, MfgColors.Profit, MfgColors.ProfitTint)
                TransactionType.Withdrawal -> IconBadge(Res.drawable.ic_up, MfgColors.Error, MfgColors.ErrorTint)
                TransactionType.InternalTransfer -> IconBadge(Res.drawable.ic_swap)
                TransactionType.ClientTransfer -> IconBadge(Res.drawable.ic_client)
            }
            Column(Modifier.weight(1f)) {
                Text(transaction.label(), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
                // The day is already the heading above, so this line says something else.
                Text(
                    text = when {
                        transaction.day == TransactionDay.JustNow -> transaction.day.label()
                        // The title names where the money went, so name where it came from.
                        transaction.type == TransactionType.InternalTransfer -> transaction.account.other().label()
                        else -> transaction.account.label()
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MfgColors.TextMuted,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = transaction.signedAmount(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (incoming) MfgColors.Profit else MfgColors.Text,
                )
                Text(
                    text = transaction.status.label(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (pending) MfgColors.Pending else MfgColors.TextMuted,
                )
            }
        }
        if (open) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DetailLine(stringResource(Res.string.tx_number), transaction.id.leftToRight())
                DetailLine(stringResource(Res.string.tx_account), transaction.account.label())
            }
        }
    }
}

@Composable
private fun DetailLine(name: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(start = 58.dp)) {
        Text(name, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelMedium, color = MfgColors.Text)
    }
}
