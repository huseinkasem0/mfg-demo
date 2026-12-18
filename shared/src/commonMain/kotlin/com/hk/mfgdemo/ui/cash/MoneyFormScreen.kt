package com.hk.mfgdemo.ui.cash

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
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
import com.hk.mfgdemo.resources.back
import com.hk.mfgdemo.resources.balance_after
import com.hk.mfgdemo.resources.client_change
import com.hk.mfgdemo.resources.client_none
import com.hk.mfgdemo.resources.client_search
import com.hk.mfgdemo.resources.client_transfer
import com.hk.mfgdemo.resources.deposit
import com.hk.mfgdemo.resources.enter_amount
import com.hk.mfgdemo.resources.enter_phone
import com.hk.mfgdemo.resources.flip
import com.hk.mfgdemo.resources.from
import com.hk.mfgdemo.resources.ic_back
import com.hk.mfgdemo.resources.ic_check
import com.hk.mfgdemo.resources.ic_client
import com.hk.mfgdemo.resources.ic_market
import com.hk.mfgdemo.resources.ic_swap
import com.hk.mfgdemo.resources.ic_wallet
import com.hk.mfgdemo.resources.internal_title
import com.hk.mfgdemo.resources.mt5_first
import com.hk.mfgdemo.resources.next
import com.hk.mfgdemo.resources.not_enough
import com.hk.mfgdemo.resources.note_optional
import com.hk.mfgdemo.resources.phone_note
import com.hk.mfgdemo.resources.pick_account
import com.hk.mfgdemo.resources.pick_client
import com.hk.mfgdemo.resources.review
import com.hk.mfgdemo.resources.see_activity
import com.hk.mfgdemo.resources.sent_deposit_note
import com.hk.mfgdemo.resources.sent_internal
import com.hk.mfgdemo.resources.sent_internal_note
import com.hk.mfgdemo.resources.sent_request
import com.hk.mfgdemo.resources.sent_withdraw_note
import com.hk.mfgdemo.resources.sheet_phone
import com.hk.mfgdemo.resources.slide
import com.hk.mfgdemo.resources.to
import com.hk.mfgdemo.resources.withdraw
import com.hk.mfgdemo.ui.components.AnimatedCheck
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.BigAmount
import com.hk.mfgdemo.ui.components.Chevron
import com.hk.mfgdemo.ui.components.EmptyMessage
import com.hk.mfgdemo.ui.components.FormPage
import com.hk.mfgdemo.ui.components.IconBadge
import com.hk.mfgdemo.ui.components.Keypad
import com.hk.mfgdemo.ui.components.LabelledField
import com.hk.mfgdemo.ui.components.SegmentedChoice
import com.hk.mfgdemo.ui.components.SlideToConfirm
import com.hk.mfgdemo.ui.components.pressable
import com.hk.mfgdemo.ui.format.format
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.format.leftToRight
import com.hk.mfgdemo.ui.motion.StatusBarIcons
import com.hk.mfgdemo.ui.motion.prefersReducedMotion
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Deposit, withdrawal and transfers share one screen: choose the amount here, then check and send on a sheet.
 * Paying a client starts with choosing who.
 */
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
    val sent = form.sent

    when {
        sent != null -> SentScreen(form, sent, onOpenHistory)
        kind == FormKind.Client && form.client == null ->
            ClientScreen(form, viewModel.clients, onBack, viewModel::onClientSearch, viewModel::onClientPick)
        else -> AmountScreen(form, accounts, viewModel, onBack, onSwitchKind)
    }
}

private fun FormKind.title(): StringResource = when (this) {
    FormKind.Deposit -> Res.string.deposit
    FormKind.Withdraw -> Res.string.withdraw
    FormKind.Internal -> Res.string.internal_title
    FormKind.Client -> Res.string.client_transfer
}

@Composable
private fun AmountScreen(
    form: MoneyForm,
    accounts: AccountsState,
    viewModel: MoneyFormViewModel,
    onBack: () -> Unit,
    onSwitchKind: (FormKind) -> Unit,
) {
    var choosingAccount by rememberSaveable { mutableStateOf(false) }
    var reviewing by rememberSaveable { mutableStateOf(false) }
    val problem = form.amountProblem(accounts)
    StatusBarIcons(dark = false)

    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        val keyHeight = if (maxHeight < 680.dp) 52.dp else 66.dp

        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(onBack)
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (form.kind == FormKind.Deposit || form.kind == FormKind.Withdraw) {
                        SegmentedChoice(
                            options = listOf(FormKind.Deposit, FormKind.Withdraw),
                            selected = form.kind,
                            label = { stringResource(it.title()) },
                            onSelect = { if (it != form.kind) onSwitchKind(it) },
                        )
                    } else {
                        Text(
                            text = stringResource(form.kind.title()),
                            style = MaterialTheme.typography.titleMedium,
                            color = MfgColors.Text,
                            modifier = Modifier.semantics { heading() },
                        )
                    }
                }
                // Balances the back button, so the middle stays in the middle.
                Spacer(Modifier.size(48.dp))
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                TypedAmount(form.amountText)
                AmountNote(form, accounts, problem)
            }
            Box(Modifier.padding(horizontal = 20.dp)) {
                when (form.kind) {
                    FormKind.Deposit -> AccountChip(
                        label = stringResource(Res.string.to),
                        account = accounts.account(form.account),
                        onClick = { choosingAccount = true },
                    )
                    FormKind.Internal -> FlipChip(accounts.account(form.account), accounts.account(form.account.other()), viewModel::onFlip)
                    FormKind.Withdraw -> TextButton(onClick = { onSwitchKind(FormKind.Internal) }) {
                        Text(stringResource(Res.string.mt5_first), style = MaterialTheme.typography.labelMedium, color = MfgColors.Yellow)
                    }
                    FormKind.Client -> ClientChip(form.client?.name.orEmpty(), onClick = { viewModel.onClientSearch("") })
                }
            }
            QuickAmounts(form, accounts, viewModel::onAmountPick)
            Keypad(viewModel::onKey, viewModel::onAmountClear, keyHeight, Modifier.padding(horizontal = 12.dp))
            AppButton(
                text = stringResource(
                    when (problem) {
                        RequestProblem.NoAmount -> Res.string.enter_amount
                        RequestProblem.NotEnoughBalance -> Res.string.not_enough
                        else -> Res.string.next
                    },
                ),
                onClick = { reviewing = true },
                enabled = problem == null,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }

    if (choosingAccount) {
        AccountSheet(
            accounts = accounts,
            selected = form.account,
            onPick = {
                viewModel.onAccountPick(it)
                choosingAccount = false
            },
            onDismiss = { choosingAccount = false },
        )
    }
    if (reviewing) ReviewSheet(form, accounts, viewModel, onDismiss = { reviewing = false })
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    val scale = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
        Icon(
            painter = painterResource(Res.drawable.ic_back),
            contentDescription = stringResource(Res.string.back),
            tint = MfgColors.Text,
            modifier = Modifier.size(24.dp).scale(scaleX = scale, scaleY = 1f),
        )
    }
}

/** Shows exactly what was typed, grouped by thousands. */
@Composable
private fun TypedAmount(typed: String) {
    val style = MaterialTheme.typography.displayLarge
    val whole = typed.substringBefore('.').ifEmpty { "0" }.reversed().chunked(3).joinToString(",").reversed()
    val text = "$" + whole + typed.substring(typed.substringBefore('.').length)
    val scale by animateFloatAsState(
        targetValue = when {
            text.length <= 7 -> 1.2f
            text.length <= 10 -> 0.95f
            else -> 0.72f
        },
        animationSpec = spring(dampingRatio = 0.8f),
    )

    Text(
        text = text,
        style = style.copy(fontSize = style.fontSize * scale, textDirection = TextDirection.Ltr),
        color = if (typed.isEmpty()) MfgColors.Divider else MfgColors.Text,
        maxLines = 1,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun AmountNote(form: MoneyForm, accounts: AccountsState, problem: RequestProblem?) {
    val source = accounts.account(form.account)
    val tooMuch = problem == RequestProblem.NotEnoughBalance
    val text = if (form.kind == FormKind.Deposit) {
        stringResource(Res.string.balance_after) + "  " + form.balanceAfter(accounts).format().leftToRight()
    } else {
        source.kind.label() + "  " + source.balance.format().leftToRight()
    }
    Text(text, style = MaterialTheme.typography.bodyLarge, color = if (tooMuch) MfgColors.Error else MfgColors.TextMuted)
}

@Composable
private fun AccountChip(label: String, account: Account, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .pressable(onClick)
            .background(MfgColors.Card, CircleShape)
            .heightIn(min = 52.dp)
            .padding(start = 8.dp, end = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(account.kind.icon(), size = 38)
        Text(label, style = MaterialTheme.typography.labelLarge, color = MfgColors.TextMuted)
        Text(account.kind.label(), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
        Icon(
            painter = painterResource(Res.drawable.ic_back),
            contentDescription = null,
            tint = MfgColors.TextMuted,
            modifier = Modifier.size(16.dp).rotate(-90f),
        )
    }
}

@Composable
private fun FlipChip(from: Account, to: Account, onFlip: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(MfgColors.Card, CircleShape).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlipSide(stringResource(Res.string.from), from, Modifier.weight(1f))
        Box(
            modifier = Modifier.size(52.dp).pressable(onFlip).background(MfgColors.Yellow, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_swap),
                contentDescription = stringResource(Res.string.flip),
                tint = MfgColors.OnYellow,
                modifier = Modifier.size(24.dp),
            )
        }
        FlipSide(stringResource(Res.string.to), to, Modifier.weight(1f))
    }
}

@Composable
private fun FlipSide(side: String, account: Account, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(side, style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        Text(account.kind.label(), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text, maxLines = 1)
    }
}

@Composable
private fun ClientChip(name: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .pressable(onClick)
            .background(MfgColors.Card, CircleShape)
            .heightIn(min = 52.dp)
            .padding(start = 8.dp, end = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(Res.drawable.ic_client, size = 38)
        Text(name, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
        Text(stringResource(Res.string.client_change), style = MaterialTheme.typography.labelMedium, color = MfgColors.Yellow)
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

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        choices.forEach { (label, amount) ->
            val selected = amount.isPositive && form.amount == amount
            val fill by animateColorAsState(if (selected) MfgColors.Text else MfgColors.Card)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(fill)
                    .selectable(selected = selected, role = Role.Button, onClick = { onPick(amount) })
                    .heightIn(min = 48.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) MfgColors.OnYellow else MfgColors.Text)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Sheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
        containerColor = MfgColors.Card,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MfgColors.Text,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}

@Composable
private fun AccountSheet(accounts: AccountsState, selected: AccountKind, onPick: (AccountKind) -> Unit, onDismiss: () -> Unit) {
    Sheet(stringResource(Res.string.pick_account), onDismiss) {
        Column(Modifier.selectableGroup()) {
            AccountKind.entries.forEach { kind ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .selectable(selected = kind == selected, role = Role.RadioButton, onClick = { onPick(kind) })
                        .heightIn(min = 76.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(kind.icon())
                    Column(Modifier.weight(1f)) {
                        Text(kind.label(), style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
                        Text(
                            text = accounts.account(kind).balance.format().leftToRight(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MfgColors.TextMuted,
                        )
                    }
                    if (kind == selected) {
                        IconBadge(Res.drawable.ic_check, tint = MfgColors.OnYellow, background = MfgColors.Yellow, size = 30)
                    }
                }
            }
        }
    }
}

/** The last look before money moves: what, from where, to where, and the slide that sends it. */
@Composable
private fun ReviewSheet(form: MoneyForm, accounts: AccountsState, viewModel: MoneyFormViewModel, onDismiss: () -> Unit) {
    val source = accounts.account(form.account).kind.label()
    val ready = form.problem(accounts) == null && !form.sending

    Sheet(stringResource(Res.string.review), onDismiss) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { BigAmount(form.amount, MfgColors.Yellow) }
        when (form.kind) {
            FormKind.Deposit -> {
                ReviewLine(stringResource(Res.string.from), "Whish")
                ReviewLine(stringResource(Res.string.to), source)
            }
            FormKind.Withdraw -> {
                ReviewLine(stringResource(Res.string.from), source)
                ReviewLine(stringResource(Res.string.to), "Whish")
            }
            FormKind.Internal -> {
                ReviewLine(stringResource(Res.string.from), source)
                ReviewLine(stringResource(Res.string.to), form.account.other().label())
            }
            FormKind.Client -> {
                ReviewLine(stringResource(Res.string.from), source)
                ReviewLine(stringResource(Res.string.to), form.client?.name.orEmpty())
            }
        }
        ReviewLine(stringResource(Res.string.balance_after), form.balanceAfter(accounts).format().leftToRight())
        if (form.kind == FormKind.Withdraw) {
            LabelledField(
                label = stringResource(Res.string.sheet_phone),
                value = form.phone,
                onValueChange = viewModel::onPhoneChange,
                prefix = "+961",
                keyboardType = KeyboardType.Phone,
            )
            Text(stringResource(Res.string.phone_note), style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
        }
        if (form.kind == FormKind.Client) {
            LabelledField(
                label = stringResource(Res.string.note_optional),
                value = form.note,
                onValueChange = viewModel::onNoteChange,
                followTextDirection = true,
            )
        }
        SlideToConfirm(
            text = stringResource(if (ready) Res.string.slide else Res.string.enter_phone),
            enabled = ready,
            onConfirm = viewModel::onSubmit,
        )
    }
}

@Composable
private fun ReviewLine(name: String, value: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, style = MaterialTheme.typography.bodyLarge, color = MfgColors.TextMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
    }
}

@Composable
private fun ClientScreen(
    form: MoneyForm,
    clients: List<Client>,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onPick: (Client) -> Unit,
) {
    FormPage(title = stringResource(Res.string.pick_client), onBack = onBack, footer = {}) {
        LabelledField(
            label = stringResource(Res.string.client_search),
            value = form.clientQuery,
            onValueChange = onSearch,
            followTextDirection = true,
            labelInside = true,
        )
        val found = clients.search(form.clientQuery)
        if (found.isEmpty()) EmptyMessage(stringResource(Res.string.client_none))
        Column {
            found.forEach { client ->
                Row(
                    modifier = Modifier.fillMaxWidth().pressable { onPick(client) }.heightIn(min = 76.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(Res.drawable.ic_client)
                    Column(Modifier.weight(1f)) {
                        Text(client.name, style = MaterialTheme.typography.labelLarge, color = MfgColors.Text)
                        Text(client.phone.leftToRight(), style = MaterialTheme.typography.labelMedium, color = MfgColors.TextMuted)
                    }
                    Chevron(MfgColors.TextMuted)
                }
            }
        }
    }
}

private fun AccountKind.icon(): DrawableResource =
    if (this == AccountKind.Mt5) Res.drawable.ic_market else Res.drawable.ic_wallet

/** Yellow floods the whole screen from the bottom, where the finger just let go. */
@Composable
private fun SentScreen(form: MoneyForm, sent: Transaction, onOpenHistory: () -> Unit) {
    val amount = sent.amount.format().leftToRight()
    val flood = remember { Animatable(if (prefersReducedMotion()) 1f else 0f) }
    LaunchedEffect(Unit) { flood.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
    StatusBarIcons(dark = flood.value > 0.9f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val center = Offset(size.width / 2, size.height)
                drawCircle(MfgColors.Yellow, radius = size.height * 1.15f * flood.value, center = center)
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            AnimatedCheck()
            BigAmount(sent.amount, MfgColors.OnYellow, Modifier.padding(top = 12.dp))
            Text(
                text = if (sent.status == TransactionStatus.Completed) stringResource(Res.string.sent_internal) else stringResource(Res.string.sent_request),
                style = MaterialTheme.typography.headlineMedium,
                color = MfgColors.OnYellow,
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
                color = MfgColors.OnYellow,
                textAlign = TextAlign.Center,
            )
        }
        AppButton(
            text = stringResource(Res.string.see_activity),
            onClick = onOpenHistory,
            container = MfgColors.OnYellow,
            content = MfgColors.Yellow,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
