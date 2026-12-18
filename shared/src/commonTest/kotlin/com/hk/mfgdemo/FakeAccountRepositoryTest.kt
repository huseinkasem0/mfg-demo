package com.hk.mfgdemo

import com.hk.mfgdemo.data.fake.FakeAccountRepository
import com.hk.mfgdemo.domain.model.AccountKind
import com.hk.mfgdemo.domain.model.MoneyRequest
import com.hk.mfgdemo.domain.model.RequestProblem
import com.hk.mfgdemo.domain.model.TransactionStatus
import com.hk.mfgdemo.domain.model.usd
import com.hk.mfgdemo.domain.repo.SubmitResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class FakeAccountRepositoryTest {
    private fun TestScope.repository() = FakeAccountRepository(CoroutineScope(coroutineContext))

    @Test
    fun depositArrivesOnlyAfterApproval() = runTest {
        val repository = repository()
        repository.submit("a", MoneyRequest.Deposit(usd(100), AccountKind.Mt5))
        assertEquals(usd(850), repository.state.value.mt5.balance)
        assertEquals(1, repository.state.value.pendingCount)
        advanceUntilIdle()
        assertEquals(usd(950), repository.state.value.mt5.balance)
        assertEquals(0, repository.state.value.pendingCount)
    }

    @Test
    fun withdrawalHoldsTheMoneyAtOnce() = runTest {
        val repository = repository()
        repository.submit("a", MoneyRequest.Withdraw(usd(300), "70123456"))
        assertEquals(usd(100), repository.state.value.wallet.balance)
        val second = repository.submit("b", MoneyRequest.Withdraw(usd(300), "70123456"))
        assertEquals(SubmitResult.Rejected(RequestProblem.NotEnoughBalance), second)
        advanceUntilIdle()
        assertEquals(usd(100), repository.state.value.wallet.balance)
        assertEquals(TransactionStatus.Completed, repository.state.value.transactions.first().status)
    }

    @Test
    fun internalTransferKeepsTheTotal() = runTest {
        val repository = repository()
        val total = repository.state.value.total
        repository.submit("a", MoneyRequest.Internal(usd(400), AccountKind.Wallet))
        assertEquals(usd(0), repository.state.value.wallet.balance)
        assertEquals(usd(1250), repository.state.value.mt5.balance)
        assertEquals(total, repository.state.value.total)
    }

    @Test
    fun sameRequestTwiceCountsOnce() = runTest {
        val repository = repository()
        val request = MoneyRequest.Withdraw(usd(50), "70123456")
        val first = repository.submit("same", request)
        val again = repository.submit("same", request)
        assertEquals(first, again)
        assertEquals(usd(350), repository.state.value.wallet.balance)
        assertEquals(4, repository.state.value.transactions.size)
        advanceUntilIdle()
    }

    @Test
    fun rejectsBadRequests() = runTest {
        val repository = repository()
        assertEquals(
            SubmitResult.Rejected(RequestProblem.NoAmount),
            repository.submit("a", MoneyRequest.Deposit(usd(0), AccountKind.Wallet)),
        )
        assertEquals(
            SubmitResult.Rejected(RequestProblem.BadPhone),
            repository.submit("b", MoneyRequest.Withdraw(usd(10), "70")),
        )
        assertEquals(3, repository.state.value.transactions.size)
    }
}
