package com.hk.mfgdemo.domain.model

enum class AccountKind { Mt5, Wallet }

data class Account(
    val kind: AccountKind,
    val number: String?,
    val balance: Money,
)

enum class TransactionType { Deposit, Withdrawal, InternalTransfer, ClientTransfer }

enum class TransactionStatus { Pending, Completed }

/** Enough for the demo. The real API should give a full timestamp. */
enum class TransactionDay { JustNow, Today, Yesterday }

data class Transaction(
    val id: String,
    val type: TransactionType,
    val account: AccountKind,
    val amount: Money,
    val status: TransactionStatus,
    val day: TransactionDay,
    /** The client who received the money, for a client transfer. */
    val clientName: String? = null,
)

/** Everything the signed-in client owns. Newest transaction first. */
data class AccountsState(
    val mt5: Account,
    val wallet: Account,
    val todayProfit: Money,
    /** Total balance at the end of each recent day, oldest first. Today is not in it. */
    val recentTotals: List<Money>,
    val transactions: List<Transaction>,
) {
    val total: Money get() = mt5.balance + wallet.balance
    val pendingCount: Int get() = transactions.count { it.status == TransactionStatus.Pending }

    fun account(kind: AccountKind): Account = when (kind) {
        AccountKind.Mt5 -> mt5
        AccountKind.Wallet -> wallet
    }

    fun withBalance(kind: AccountKind, balance: Money): AccountsState = when (kind) {
        AccountKind.Mt5 -> copy(mt5 = mt5.copy(balance = balance))
        AccountKind.Wallet -> copy(wallet = wallet.copy(balance = balance))
    }
}
