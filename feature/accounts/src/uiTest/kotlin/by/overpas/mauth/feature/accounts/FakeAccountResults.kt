package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.account.result.AccountResults
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

class FakeAccountResults : AccountResults {

    override val results: Flow<AccountResult>
        field = MutableSharedFlow<AccountResult>(extraBufferCapacity = 1)

    override fun post(result: AccountResult) {
        results.tryEmit(result)
    }
}
