package com.hk.mfgdemo.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Transaction
import com.hk.mfgdemo.domain.model.TransactionStatus
import com.hk.mfgdemo.domain.model.TransactionType
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.ic_down
import com.hk.mfgdemo.resources.ic_swap
import com.hk.mfgdemo.resources.ic_up
import com.hk.mfgdemo.resources.nav_history
import com.hk.mfgdemo.ui.components.PageScaffold
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.format.signedAmount
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistoryScreen(accounts: AccountsState) {
    PageScaffold(title = stringResource(Res.string.nav_history)) {
        Column {
            accounts.transactions.forEach { TransactionRow(it) }
        }
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val incoming = transaction.type == TransactionType.Deposit
    val pending = transaction.status == TransactionStatus.Pending

    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).background(MfgColors.Card, RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(transaction.type.icon()),
                contentDescription = null,
                tint = if (incoming) MfgColors.Profit else MfgColors.Text,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(transaction.label(), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
            Text(
                text = transaction.day.label() + " · " + transaction.id.leftToRight(),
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
}

private fun TransactionType.icon(): DrawableResource = when (this) {
    TransactionType.Deposit -> Res.drawable.ic_down
    TransactionType.Withdrawal -> Res.drawable.ic_up
    TransactionType.InternalTransfer -> Res.drawable.ic_swap
}
