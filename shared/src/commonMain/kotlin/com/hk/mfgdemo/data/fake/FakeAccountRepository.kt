package com.hk.mfgdemo.data.fake

import com.hk.mfgdemo.domain.model.Account
import com.hk.mfgdemo.domain.model.AccountKind
import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Client
import com.hk.mfgdemo.domain.model.MoneyRequest
import com.hk.mfgdemo.domain.model.Transaction
import com.hk.mfgdemo.domain.model.TransactionDay
import com.hk.mfgdemo.domain.model.TransactionStatus
import com.hk.mfgdemo.domain.model.TransactionType
import com.hk.mfgdemo.domain.model.findProblem
import com.hk.mfgdemo.domain.model.usd
import com.hk.mfgdemo.domain.repo.AccountRepository
import com.hk.mfgdemo.domain.repo.SubmitResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Made-up money, kept in memory only. Closing the app resets it.
 *
 * Deposits and withdrawals start as pending. After [approvalDelayMillis] they complete on their own,
 * to play the part of the company's staff approving them.
 */
class FakeAccountRepository(
    private val scope: CoroutineScope,
    private val approvalDelayMillis: Long = 12_000,
) : AccountRepository {

    private val mutex = Mutex()
    private val handled = mutableMapOf<String, Transaction>()
    private var nextNumber = 4
    private val mutableState = MutableStateFlow(startingState)

    override val state: StateFlow<AccountsState> = mutableState.asStateFlow()

    override val clients = listOf(
        Client("c1", "زبون تجريبي 1", "03 000 001"),
        Client("c2", "زبون تجريبي 2", "70 000 002"),
        Client("c3", "زبون تجريبي 3", "71 000 003"),
    )

    /** Puts the starting balances back, ready for the next showing. */
    suspend fun reset() = mutex.withLock {
        handled.clear()
        mutableState.value = startingState
    }

    override suspend fun submit(requestId: String, request: MoneyRequest): SubmitResult = mutex.withLock {
        handled[requestId]?.let { return@withLock SubmitResult.Accepted(it) }

        val current = mutableState.value
        request.findProblem(current)?.let { return@withLock SubmitResult.Rejected(it) }

        val transaction = newTransaction(request)
        val moved = when (request) {
            // The money arrives when the deposit is approved.
            is MoneyRequest.Deposit -> current
            // Held at once, so the same money cannot be withdrawn twice.
            is MoneyRequest.Withdraw ->
                current.withBalance(AccountKind.Wallet, current.wallet.balance - request.amount)
            is MoneyRequest.Internal -> current
                .withBalance(request.from, current.account(request.from).balance - request.amount)
                .withBalance(request.to, current.account(request.to).balance + request.amount)
            is MoneyRequest.ToClient ->
                current.withBalance(AccountKind.Wallet, current.wallet.balance - request.amount)
        }
        mutableState.value = moved.copy(transactions = listOf(transaction) + moved.transactions)
        handled[requestId] = transaction

        if (transaction.status == TransactionStatus.Pending) {
            scope.launch {
                delay(approvalDelayMillis)
                approve(transaction)
            }
        }
        SubmitResult.Accepted(transaction)
    }

    private suspend fun approve(transaction: Transaction) = mutex.withLock {
        val current = mutableState.value
        // Nothing to approve if the demo was reset in the meantime.
        if (current.transactions.none { it.id == transaction.id }) return@withLock
        val credited = if (transaction.type == TransactionType.Deposit) {
            current.withBalance(
                transaction.account,
                current.account(transaction.account).balance + transaction.amount,
            )
        } else {
            current
        }
        mutableState.value = credited.copy(
            transactions = credited.transactions.map {
                if (it.id == transaction.id) it.copy(status = TransactionStatus.Completed) else it
            },
        )
    }

    private fun newTransaction(request: MoneyRequest): Transaction {
        val id = "DEMO-" + nextNumber.toString().padStart(4, '0')
        nextNumber++
        return Transaction(
            id = id,
            type = when (request) {
                is MoneyRequest.Deposit -> TransactionType.Deposit
                is MoneyRequest.Withdraw -> TransactionType.Withdrawal
                is MoneyRequest.Internal -> TransactionType.InternalTransfer
                is MoneyRequest.ToClient -> TransactionType.ClientTransfer
            },
            account = when (request) {
                is MoneyRequest.Deposit -> request.to
                is MoneyRequest.Withdraw -> AccountKind.Wallet
                is MoneyRequest.Internal -> request.to
                is MoneyRequest.ToClient -> AccountKind.Wallet
            },
            amount = request.amount,
            status = when (request) {
                is MoneyRequest.Deposit, is MoneyRequest.Withdraw -> TransactionStatus.Pending
                is MoneyRequest.Internal, is MoneyRequest.ToClient -> TransactionStatus.Completed
            },
            day = TransactionDay.JustNow,
            clientName = (request as? MoneyRequest.ToClient)?.client?.name,
        )
    }

    private companion object {
        val startingState = AccountsState(
            mt5 = Account(AccountKind.Mt5, "100234", usd(850)),
            wallet = Account(AccountKind.Wallet, null, usd(400)),
            todayProfit = usd(86, 40),
            recentTotals = listOf(610L, 655, 640, 720, 705, 790, 850, 820, 905, 960, 1010, 973).map { usd(it) },
            transactions = listOf(
                Transaction("DEMO-0003", TransactionType.InternalTransfer, AccountKind.Mt5, usd(40), TransactionStatus.Completed, TransactionDay.Today),
                Transaction("DEMO-0002", TransactionType.Deposit, AccountKind.Wallet, usd(250), TransactionStatus.Completed, TransactionDay.Yesterday),
                Transaction("DEMO-0001", TransactionType.Withdrawal, AccountKind.Wallet, usd(60), TransactionStatus.Completed, TransactionDay.Yesterday),
            ),
        )
    }
}
