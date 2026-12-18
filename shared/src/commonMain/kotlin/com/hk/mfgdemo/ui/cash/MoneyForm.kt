package com.hk.mfgdemo.ui.cash

import com.hk.mfgdemo.domain.model.AccountKind
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Client
import com.hk.mfgdemo.domain.model.Currency
import com.hk.mfgdemo.domain.model.Money
import com.hk.mfgdemo.domain.model.MoneyRequest
import com.hk.mfgdemo.domain.model.RequestProblem
import com.hk.mfgdemo.domain.model.Transaction
import com.hk.mfgdemo.domain.model.findProblem
import com.hk.mfgdemo.domain.model.parseAmount

enum class FormKind { Deposit, Withdraw, Internal, Client }

/** What the person has typed so far on a deposit, withdrawal or transfer screen. */
data class MoneyForm(
    val kind: FormKind,
    val amountText: String = "",
    /** Deposit: where to. Internal transfer: where from. A withdrawal is always from the wallet. */
    val account: AccountKind = if (kind == FormKind.Deposit) AccountKind.Mt5 else AccountKind.Wallet,
    val phone: String = "",
    val clientQuery: String = "",
    val client: Client? = null,
    val note: String = "",
    val sending: Boolean = false,
    val sent: Transaction? = null,
) {
    val amount: Money get() = parseAmount(amountText, Currency.USD) ?: Money(0, Currency.USD)

    val request: MoneyRequest
        get() = when (kind) {
            FormKind.Deposit -> MoneyRequest.Deposit(amount, account)
            FormKind.Withdraw -> MoneyRequest.Withdraw(amount, phone)
            FormKind.Internal -> MoneyRequest.Internal(amount, account)
            FormKind.Client -> MoneyRequest.ToClient(amount, client, note)
        }

    fun problem(accounts: AccountsState): RequestProblem? = request.findProblem(accounts)

    /** Only what is wrong with the amount itself. The rest is asked for on the confirmation sheet. */
    fun amountProblem(accounts: AccountsState): RequestProblem? =
        problem(accounts)?.takeIf { it == RequestProblem.NoAmount || it == RequestProblem.NotEnoughBalance }

    fun balanceAfter(accounts: AccountsState): Money {
        val balance = accounts.account(account).balance
        return if (kind == FormKind.Deposit) balance + amount else balance - amount
    }
}
