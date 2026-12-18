package com.hk.mfgdemo.domain.model

enum class TransactionFilter { All, Pending, Deposits, Withdrawals, Transfers }

fun List<Transaction>.filtered(filter: TransactionFilter, query: String): List<Transaction> {
    val text = query.trim().toLatinDigits()
    return filter { transaction ->
        val fits = when (filter) {
            TransactionFilter.All -> true
            TransactionFilter.Pending -> transaction.status == TransactionStatus.Pending
            TransactionFilter.Deposits -> transaction.type == TransactionType.Deposit
            TransactionFilter.Withdrawals -> transaction.type == TransactionType.Withdrawal
            TransactionFilter.Transfers ->
                transaction.type == TransactionType.InternalTransfer || transaction.type == TransactionType.ClientTransfer
        }
        fits && (
            text.isEmpty() ||
                transaction.id.contains(text, ignoreCase = true) ||
                transaction.clientName.orEmpty().contains(text, ignoreCase = true) ||
                transaction.amount.plainText().contains(text)
            )
    }
}
