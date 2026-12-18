package com.hk.mfgdemo

import com.hk.mfgdemo.data.fake.FakeAccountRepository
import com.hk.mfgdemo.data.fake.FakeMarketRepository
import com.hk.mfgdemo.domain.repo.AccountRepository
import com.hk.mfgdemo.domain.repo.MarketRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Chooses which data the app runs on. To go live, replace the fake repository here. */
object AppContainer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val fakeAccounts by lazy { FakeAccountRepository(scope) }

    val accounts: AccountRepository get() = fakeAccounts
    val market: MarketRepository by lazy { FakeMarketRepository() }

    /** Demo only. Remove together with the fake data. */
    fun resetDemo() {
        scope.launch { fakeAccounts.reset() }
    }
}
