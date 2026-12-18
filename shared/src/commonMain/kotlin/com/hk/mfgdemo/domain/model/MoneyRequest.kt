package com.hk.mfgdemo.domain.model

sealed interface MoneyRequest {
    val amount: Money

    data class Deposit(override val amount: Money, val to: AccountKind) : MoneyRequest

    /** Withdrawals leave from the wallet only, and are paid to a Whish phone number. */
    data class Withdraw(override val amount: Money, val phone: String) : MoneyRequest

    data class Internal(override val amount: Money, val from: AccountKind) : MoneyRequest {
        val to: AccountKind get() = from.other()
    }

    /** Agents only: pays a client out of the agent's own wallet. */
    data class ToClient(override val amount: Money, val client: Client?, val note: String) : MoneyRequest
}

enum class RequestProblem { NoAmount, NotEnoughBalance, BadPhone, NoClient }

fun AccountKind.other(): AccountKind =
    if (this == AccountKind.Mt5) AccountKind.Wallet else AccountKind.Mt5

/** A Lebanese number without +961: 7 digits, or 8 such as 70 123 456. A leading zero is dropped. */
fun cleanPhone(raw: String): String =
    raw.toLatinDigits().filter { it in '0'..'9' }.removePrefix("0").take(8)

fun isValidPhone(phone: String): Boolean = phone.length in 7..8 && phone.all { it in '0'..'9' }

/** The one place that decides whether a request may go out. The server must check again. */
fun MoneyRequest.findProblem(state: AccountsState): RequestProblem? {
    if (!amount.isPositive) return RequestProblem.NoAmount
    val source = when (this) {
        is MoneyRequest.Deposit -> null
        is MoneyRequest.Withdraw -> state.wallet
        is MoneyRequest.Internal -> state.account(from)
        is MoneyRequest.ToClient -> state.wallet
    }
    return when {
        source != null && amount > source.balance -> RequestProblem.NotEnoughBalance
        this is MoneyRequest.Withdraw && !isValidPhone(phone) -> RequestProblem.BadPhone
        this is MoneyRequest.ToClient && client == null -> RequestProblem.NoClient
        else -> null
    }
}
