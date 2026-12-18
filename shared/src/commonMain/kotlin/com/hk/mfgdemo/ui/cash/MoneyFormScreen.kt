package com.hk.mfgdemo.ui.cash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hk.mfgdemo.AppContainer
import com.hk.mfgdemo.domain.model.Account
import com.hk.mfgdemo.domain.model.AccountKind
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Client
import com.hk.mfgdemo.domain.model.Money
import com.hk.mfgdemo.domain.model.RequestProblem
import com.hk.mfgdemo.domain.model.Transaction
import com.hk.mfgdemo.domain.model.TransactionStatus
import com.hk.mfgdemo.domain.model.other
import com.hk.mfgdemo.domain.model.search
import com.hk.mfgdemo.domain.model.usd
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.all
import com.hk.mfgdemo.resources.amount_usd
import com.hk.mfgdemo.resources.available
import com.hk.mfgdemo.resources.balance_after
import com.hk.mfgdemo.resources.client_change
import com.hk.mfgdemo.resources.client_none
import com.hk.mfgdemo.resources.client_search
import com.hk.mfgdemo.resources.client_send_amount
import com.hk.mfgdemo.resources.client_transfer
import com.hk.mfgdemo.resources.deposit
import com.hk.mfgdemo.resources.deposit_amount
import com.hk.mfgdemo.resources.deposit_to
import com.hk.mfgdemo.resources.enter_amount
import com.hk.mfgdemo.resources.enter_phone
import com.hk.mfgdemo.resources.flip
import com.hk.mfgdemo.resources.from
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.ic_market
import com.hk.mfgdemo.resources.ic_phone
import com.hk.mfgdemo.resources.ic_swap
import com.hk.mfgdemo.resources.ic_wallet
import com.hk.mfgdemo.resources.internal_title
import com.hk.mfgdemo.resources.move_amount
import com.hk.mfgdemo.resources.mt5_first
import com.hk.mfgdemo.resources.not_enough
import com.hk.mfgdemo.resources.note_optional
import com.hk.mfgdemo.resources.pay_with
import com.hk.mfgdemo.resources.phone_label
import com.hk.mfgdemo.resources.phone_note
import com.hk.mfgdemo.resources.pick_client
import com.hk.mfgdemo.resources.see_activity
import com.hk.mfgdemo.resources.sent_deposit_note
import com.hk.mfgdemo.resources.sent_internal
import com.hk.mfgdemo.resources.sent_internal_note
import com.hk.mfgdemo.resources.sent_request
import com.hk.mfgdemo.resources.sent_withdraw_note
import com.hk.mfgdemo.resources.to
import com.hk.mfgdemo.resources.whish_pay
import com.hk.mfgdemo.resources.withdraw
import com.hk.mfgdemo.resources.withdraw_amount
import com.hk.mfgdemo.ui.components.AmountField
import com.hk.mfgdemo.ui.components.AnimatedCheck
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.FormPage
import com.hk.mfgdemo.ui.components.IconBadge
import com.hk.mfgdemo.ui.components.LabelledField
import com.hk.mfgdemo.ui.components.SegmentedChoice
import com.hk.mfgdemo.ui.components.pressable
import com.hk.mfgdemo.ui.components.surface
import com.hk.mfgdemo.ui.format.format
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Deposit, withdrawal and internal transfer share one screen, because they ask for nearly the same things. */
@Composable
fun MoneyFormScreen(
    kind: FormKind,
    onBack: () -> Unit,
    onSwitchKind: (FormKind) -> Unit,
    onOpenHistory: () -> Unit,
) {
    val viewModel = viewModel { MoneyFormViewModel(AppContainer.accounts, kind) }
    val form by viewModel.form.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val problem = form.problem(accounts)
    val sent = form.sent

    if (sent != null) {
        SentMessage(form, sent, onOpenHistory)
        return
    }

    FormPage(
        title = stringResource(kind.title()),
        onBack = onBack,
        footer = {
            if (kind != FormKind.Internal) BalanceAfter(form, accounts, problem)
            AppButton(
                text = submitText(form, problem),
                onClick = viewModel::onSubmit,
                enabled = problem == null && !form.sending,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        when (kind) {
            FormKind.Internal -> FromAndTo(form, accounts, problem, viewModel::onFlip)
            FormKind.Client -> ClientPicker(form, viewModel.clients, viewModel::onClientSearch, viewModel::onClientPick)
            FormKind.Deposit, FormKind.Withdraw -> SegmentedChoice(
                options = listOf(FormKind.Deposit, FormKind.Withdraw),
                selected = kind,
                label = { stringResource(it.title()) },
                onSelect = { if (it != kind) onSwitchKind(it) },
                fillWidth = true,
            )
        }
        AmountField(stringResource(Res.string.amount_usd), form.amountText, viewModel::onAmountChange)
        QuickAmounts(form, accounts, viewModel::onAmountPick)
        when (kind) {
            FormKind.Deposit -> DepositDetails(form, accounts, viewModel::onAccountPick)
            FormKind.Withdraw -> WithdrawDetails(
                form = form,
                accounts = accounts,
                onPhoneChange = viewModel::onPhoneChange,
                onMoveFromMt5 = { onSwitchKind(FormKind.Internal) },
            )
            FormKind.Client -> LabelledField(
                label = stringResource(Res.string.note_optional),
                value = form.note,
                onValueChange = viewModel::onNoteChange,
                followTextDirection = true,
            )
            FormKind.Internal -> Unit
        }
    }
}

private fun FormKind.title(): StringResource = when (this) {
    FormKind.Deposit -> Res.string.deposit
    FormKind.Withdraw -> Res.string.withdraw
    FormKind.Internal -> Res.string.internal_title
    FormKind.Client -> Res.string.client_transfer
}

@Composable
private fun submitText(form: MoneyForm, problem: RequestProblem?): String {
    val amount = form.amount.format().leftToRight()
    return when (problem) {
        RequestProblem.NoAmount -> stringResource(Res.string.enter_amount)
        RequestProblem.NotEnoughBalance -> stringResource(Res.string.not_enough)
        RequestProblem.BadPhone -> stringResource(Res.string.enter_phone)
        RequestProblem.NoClient -> stringResource(Res.string.pick_client)
        null -> when (form.kind) {
            FormKind.Deposit -> stringResource(Res.string.deposit_amount, amount)
            FormKind.Withdraw -> stringResource(Res.string.withdraw_amount, amount)
            FormKind.Internal -> stringResource(Res.string.move_amount, amount)
            FormKind.Client -> stringResource(Res.string.client_send_amount, amount)
        }
    }
}

@Composable
private fun BalanceAfter(form: MoneyForm, accounts: AccountsState, problem: RequestProblem?) {
    if (problem == RequestProblem.NotEnoughBalance) return
    Row(Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.balance_after),
            style = MaterialTheme.typography.bodyLarge,
            color = MfgColors.TextMuted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = form.balanceAfter(accounts).format().leftToRight(),
            style = MaterialTheme.typography.labelLarge,
            color = MfgColors.Text,
        )
    }
}

@Composable
private fun QuickAmounts(form: MoneyForm, accounts: AccountsState, onPick: (Money) -> Unit) {
    val balance = accounts.account(form.account).balance
    val choices = if (form.kind == FormKind.Deposit) {
        listOf(50L, 100L, 250L, 500L).map { "$$it" to usd(it) }
    } else {
        listOf(25, 50, 75).map { "$it%" to balance.copy(minor = balance.minor * it / 100) } +
            (stringResource(Res.string.all) to balance)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { (label, amount) ->
            val selected = amount.isPositive && form.amount == amount
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) MfgColors.Selected else MfgColors.Card)
                    .selectable(selected = selected, role = Role.Button, onClick = { onPick(amount) })
                    .heightIn(min = 48.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) MfgColors.Yellow else MfgColors.Text)
            }
        }
    }
}

@Composable
private fun DepositDetails(form: MoneyForm, accounts: AccountsState, onPick: (AccountKind) -> Unit) {
    SectionLabel(stringResource(Res.string.deposit_to))
    Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AccountKind.entries.forEach { kind ->
            val selected = kind == form.account
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) MfgColors.YellowTint else MfgColors.Card)
                    .border(if (selected) 2.dp else 1.dp, if (selected) MfgColors.Yellow else MfgColors.CardEdge, RoundedCornerShape(20.dp))
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onPick(kind) })
                    .padding(14.dp),
            ) {
                Icon(
                    painter = painterResource(if (kind == AccountKind.Mt5) Res.drawable.ic_market else Res.drawable.ic_wallet),
                    contentDescription = null,
                    tint = if (selected) MfgColors.Yellow else MfgColors.TextMuted,
                    modifier = Modifier.padding(bottom = 8.dp).size(24.dp),
                )
                Text(kind.label(), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
                Text(
                    text = accounts.account(kind).balance.format().leftToRight(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MfgColors.TextMuted,
                )
            }
        }
    }
    SectionLabel(stringResource(Res.string.pay_with))
    InfoCard(Res.drawable.ic_phone, "Whish", stringResource(Res.string.whish_pay))
}

@Composable
private fun WithdrawDetails(
    form: MoneyForm,
    accounts: AccountsState,
    onPhoneChange: (String) -> Unit,
    onMoveFromMt5: () -> Unit,
) {
    InfoCard(Res.drawable.ic_wallet, accounts.wallet.balance.format().leftToRight(), stringResource(Res.string.available))
    TextButton(onClick = onMoveFromMt5) {
        Text(stringResource(Res.string.mt5_first), style = MaterialTheme.typography.labelLarge, color = MfgColors.Yellow)
    }
    LabelledField(
        label = stringResource(Res.string.phone_label),
        value = form.phone,
        onValueChange = onPhoneChange,
        prefix = "+961",
        keyboardType = KeyboardType.Phone,
    )
    Text(stringResource(Res.string.phone_note), style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
}

@Composable
private fun ClientPicker(
    form: MoneyForm,
    clients: List<Client>,
    onSearch: (String) -> Unit,
    onPick: (Client) -> Unit,
) {
    val chosen = form.client
    if (chosen != null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MfgColors.Card, RoundedCornerShape(18.dp))
                .border(2.dp, MfgColors.Yellow, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClientName(chosen, Modifier.weight(1f))
            TextButton(onClick = { onSearch("") }) {
                Text(stringResource(Res.string.client_change), style = MaterialTheme.typography.labelLarge, color = MfgColors.Yellow)
            }
        }
        return
    }

    LabelledField(
        label = stringResource(Res.string.client_search),
        value = form.clientQuery,
        onValueChange = onSearch,
        followTextDirection = true,
    )
    val found = clients.search(form.clientQuery)
    if (found.isEmpty()) SectionLabel(stringResource(Res.string.client_none))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        found.take(5).forEach { client ->
            ClientName(
                client = client,
                modifier = Modifier
                    .fillMaxWidth()
                    .pressable { onPick(client) }
                    .surface(radius = 20)
                    .padding(12.dp),
            )
        }
    }
}

@Composable
private fun ClientName(client: Client, modifier: Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(Res.drawable.ic_client)
        Column {
            Text(client.name, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
            Text(client.phone.leftToRight(), style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
    }
}

@Composable
private fun FromAndTo(form: MoneyForm, accounts: AccountsState, problem: RequestProblem?, onFlip: () -> Unit) {
    val from = accounts.account(form.account)
    val to = accounts.account(form.account.other())

    Box(contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TransferSide(stringResource(Res.string.from), from, (from.balance - form.amount).takeIf { problem == null }, MfgColors.TextMuted)
            TransferSide(stringResource(Res.string.to), to, (to.balance + form.amount).takeIf { problem == null }, MfgColors.Profit)
        }
        IconButton(
            onClick = onFlip,
            modifier = Modifier
                .size(54.dp)
                .background(MfgColors.Yellow, RoundedCornerShape(19.dp))
                .border(4.dp, MfgColors.Background, RoundedCornerShape(19.dp)),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_swap),
                contentDescription = stringResource(Res.string.flip),
                tint = MfgColors.OnYellow,
                modifier = Modifier.size(24.dp).rotate(90f),
            )
        }
    }
}

@Composable
private fun TransferSide(side: String, account: Account, after: Money?, afterColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .surface()
            .heightIn(min = 100.dp)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(side, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
            Text(account.kind.label(), style = MaterialTheme.typography.titleMedium, color = MfgColors.Text)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(account.balance.format().leftToRight(), style = MaterialTheme.typography.titleMedium, color = MfgColors.Text)
            if (after != null) {
                Text(("→ " + after.format()).leftToRight(), style = MaterialTheme.typography.labelMedium, color = afterColor)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge, color = MfgColors.TextMuted)
}

@Composable
private fun InfoCard(icon: DrawableResource, title: String, note: String) {
    Row(
        modifier = Modifier.fillMaxWidth().surface().padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MfgColors.Text)
            Text(note, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
    }
}

@Composable
private fun SentMessage(form: MoneyForm, sent: Transaction, onOpenHistory: () -> Unit) {
    val amount = sent.amount.format().leftToRight()

    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AnimatedCheck(Modifier.padding(bottom = 10.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.displayLarge,
            color = MfgColors.Yellow,
        )
        Text(
            text = if (sent.status == TransactionStatus.Completed) stringResource(Res.string.sent_internal) else stringResource(Res.string.sent_request),
            style = MaterialTheme.typography.headlineMedium,
            color = MfgColors.Text,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = when (form.kind) {
                FormKind.Deposit -> stringResource(Res.string.sent_deposit_note, amount)
                FormKind.Withdraw -> stringResource(Res.string.sent_withdraw_note, amount, ("+961 " + form.phone).leftToRight())
                FormKind.Internal -> stringResource(Res.string.sent_internal_note, amount, sent.account.label())
                FormKind.Client -> stringResource(Res.string.sent_internal_note, amount, sent.clientName.orEmpty())
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MfgColors.TextMuted,
            textAlign = TextAlign.Center,
        )
        AppButton(
            text = stringResource(Res.string.see_activity),
            onClick = onOpenHistory,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
        )
    }
}
