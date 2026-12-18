package com.hk.mfgdemo.ui.cash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hk.mfgdemo.domain.model.AccountKind
import com.hk.mfgdemo.domain.model.Currency
import com.hk.mfgdemo.domain.model.Money
import com.hk.mfgdemo.domain.model.cleanAmountInput
import com.hk.mfgdemo.domain.model.cleanPhone
import com.hk.mfgdemo.domain.model.other
import com.hk.mfgdemo.domain.repo.AccountRepository
import com.hk.mfgdemo.domain.repo.SubmitResult
import com.hk.mfgdemo.ui.format.toInputText
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MoneyFormViewModel(
    private val repository: AccountRepository,
    kind: FormKind,
) : ViewModel() {

    // One id for the life of this form, so a double press cannot send two requests.
    private val requestId = Random.nextLong().toString() + Random.nextLong().toString()
    private val mutableForm = MutableStateFlow(MoneyForm(kind))

    val form: StateFlow<MoneyForm> = mutableForm.asStateFlow()
    val accounts = repository.state

    fun onAmountChange(text: String) =
        mutableForm.update { it.copy(amountText = cleanAmountInput(text, Currency.USD)) }

    fun onAmountPick(amount: Money) = mutableForm.update { it.copy(amountText = amount.toInputText()) }

    fun onAccountPick(account: AccountKind) = mutableForm.update { it.copy(account = account) }

    fun onFlip() = mutableForm.update { it.copy(account = it.account.other()) }

    fun onPhoneChange(text: String) = mutableForm.update { it.copy(phone = cleanPhone(text)) }

    fun onSubmit() {
        val form = mutableForm.value
        if (form.sending || form.sent != null || form.problem(accounts.value) != null) return
        mutableForm.update { it.copy(sending = true) }
        viewModelScope.launch {
            val result = repository.submit(requestId, form.request)
            mutableForm.update {
                it.copy(sending = false, sent = (result as? SubmitResult.Accepted)?.transaction)
            }
        }
    }
}
