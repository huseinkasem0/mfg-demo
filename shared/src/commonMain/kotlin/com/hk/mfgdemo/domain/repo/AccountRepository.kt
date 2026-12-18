package com.hk.mfgdemo.domain.repo

import com.hk.mfgdemo.domain.model.AccountsState
import com.hk.mfgdemo.domain.model.Client
import com.hk.mfgdemo.domain.model.MoneyRequest
import com.hk.mfgdemo.domain.model.RequestProblem
import com.hk.mfgdemo.domain.model.Transaction
import kotlinx.coroutines.flow.StateFlow

sealed interface SubmitResult {
    data class Accepted(val transaction: Transaction) : SubmitResult
    data class Rejected(val problem: RequestProblem) : SubmitResult
}

/** The screens know only this. The real API will be a second implementation of it. */
interface AccountRepository {
    val state: StateFlow<AccountsState>

    /** The clients of the signed-in agent. */
    val clients: List<Client>

    /** Sending the same [requestId] twice must never create two transactions. */
    suspend fun submit(requestId: String, request: MoneyRequest): SubmitResult
}
