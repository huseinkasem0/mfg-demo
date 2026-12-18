package com.hk.mfgdemo

import com.hk.mfgdemo.data.fake.FakeAccountRepository
import com.hk.mfgdemo.domain.repo.AccountRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Chooses which data the app runs on. To go live, replace the fake repository here. */
object AppContainer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val accounts: AccountRepository by lazy { FakeAccountRepository(scope) }
}
