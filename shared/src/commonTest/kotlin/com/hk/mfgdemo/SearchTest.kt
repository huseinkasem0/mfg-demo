package com.hk.mfgdemo

import com.hk.mfgdemo.data.fake.FakeAccountRepository
import com.hk.mfgdemo.domain.model.AccountKind
import com.hk.mfgdemo.domain.model.MoneyRequest
import com.hk.mfgdemo.domain.model.RequestProblem
import com.hk.mfgdemo.domain.model.TransactionFilter
import com.hk.mfgdemo.domain.model.filtered
import com.hk.mfgdemo.domain.model.search
import com.hk.mfgdemo.domain.model.usd
import com.hk.mfgdemo.domain.repo.SubmitResult
import com.hk.mfgdemo.ui.format.formatScaled
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchTest {
    private fun TestScope.repository() = FakeAccountRepository(CoroutineScope(coroutineContext))

    @Test
    fun clientTransferTakesFromTheWallet() = runTest {
        val repository = repository()
        val client = repository.clients.first()
        assertEquals(
            SubmitResult.Rejected(RequestProblem.NoClient),
            repository.submit("a", MoneyRequest.ToClient(usd(50), null, "")),
        )
        repository.submit("b", MoneyRequest.ToClient(usd(50), client, ""))
        assertEquals(usd(350), repository.state.value.wallet.balance)
        assertEquals(client.name, repository.state.value.transactions.first().clientName)
        assertEquals(1, repository.state.value.transactions.filtered(TransactionFilter.Transfers, client.name).size)
    }

    @Test
    fun findsClientsByNameOrPhone() = runTest {
        val clients = repository().clients
        assertEquals(3, clients.search(" ").size)
        assertEquals(listOf("c2"), clients.search("70000").map { it.id })
        assertEquals(listOf("c3"), clients.search("٧١ ٠٠٠").map { it.id })
        assertEquals(0, clients.search("لا أحد").size)
    }

    @Test
    fun filtersTransactions() = runTest {
        val all = repository().state.value.transactions
        assertEquals(3, all.filtered(TransactionFilter.All, "").size)
        assertEquals(0, all.filtered(TransactionFilter.Pending, "").size)
        assertEquals(1, all.filtered(TransactionFilter.Deposits, "").size)
        assertEquals(1, all.filtered(TransactionFilter.All, "demo-0001").size)
        assertEquals(1, all.filtered(TransactionFilter.All, "250").size)
        assertEquals(0, all.filtered(TransactionFilter.Deposits, "60").size)
    }

    @Test
    fun resetForgetsPendingRequests() = runTest {
        val repository = repository()
        repository.submit("a", MoneyRequest.Deposit(usd(100), AccountKind.Mt5))
        repository.reset()
        advanceUntilIdle()
        assertEquals(usd(850), repository.state.value.mt5.balance)
        assertEquals(3, repository.state.value.transactions.size)
    }

    @Test
    fun formatsPrices() {
        assertEquals("4,000.00", formatScaled(400_000, 2))
        assertEquals("1.15000", formatScaled(115_000, 5))
        assertEquals("-84.0", formatScaled(-840, 1))
        assertEquals("0.00120", formatScaled(120, 5))
    }
}
