package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.account.result.AccountResults
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class FakeAccountResults : AccountResults {

    override val results: Flow<AccountResult> = emptyFlow()

    val posted: List<AccountResult>
        field = mutableListOf()

    override fun post(result: AccountResult) {
        posted += result
    }
}
