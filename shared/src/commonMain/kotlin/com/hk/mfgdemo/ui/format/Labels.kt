package com.hk.mfgdemo.ui.format

import androidx.compose.runtime.Composable
import com.hk.mfgdemo.domain.model.AccountKind
import com.hk.mfgdemo.domain.model.Transaction
import com.hk.mfgdemo.domain.model.TransactionDay
import com.hk.mfgdemo.domain.model.TransactionStatus
import com.hk.mfgdemo.domain.model.TransactionType
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.account_mt5
import com.hk.mfgdemo.resources.account_wallet
import com.hk.mfgdemo.resources.day_now
import com.hk.mfgdemo.resources.day_today
import com.hk.mfgdemo.resources.day_yesterday
import com.hk.mfgdemo.resources.deposit
import com.hk.mfgdemo.resources.status_completed
import com.hk.mfgdemo.resources.status_pending
import com.hk.mfgdemo.resources.tx_internal
import com.hk.mfgdemo.resources.withdraw
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountKind.label(): String = when (this) {
    AccountKind.Mt5 -> stringResource(Res.string.account_mt5)
    AccountKind.Wallet -> stringResource(Res.string.account_wallet)
}

@Composable
fun Transaction.label(): String = when (type) {
    TransactionType.Deposit -> stringResource(Res.string.deposit)
    TransactionType.Withdrawal -> stringResource(Res.string.withdraw)
    TransactionType.InternalTransfer -> stringResource(Res.string.tx_internal, account.label())
    TransactionType.ClientTransfer -> stringResource(Res.string.tx_internal, clientName.orEmpty())
}

@Composable
fun TransactionStatus.label(): String = when (this) {
    TransactionStatus.Pending -> stringResource(Res.string.status_pending)
    TransactionStatus.Completed -> stringResource(Res.string.status_completed)
}

@Composable
fun TransactionDay.label(): String = when (this) {
    TransactionDay.JustNow -> stringResource(Res.string.day_now)
    TransactionDay.Today -> stringResource(Res.string.day_today)
    TransactionDay.Yesterday -> stringResource(Res.string.day_yesterday)
}

/** "+$100.00" for money in, "-$60.00" for money out, no sign between the person's own accounts. */
fun Transaction.signedAmount(): String = when (type) {
    TransactionType.Deposit -> "+" + amount.format()
    TransactionType.Withdrawal, TransactionType.ClientTransfer -> "-" + amount.format()
    TransactionType.InternalTransfer -> amount.format()
}.leftToRight()
