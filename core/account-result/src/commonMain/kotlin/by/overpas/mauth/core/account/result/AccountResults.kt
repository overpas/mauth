package by.overpas.mauth.core.account.result

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface AccountResults {

    val results: Flow<AccountResult>

    fun post(result: AccountResult)

    fun interface Factory {

        fun create(
            store: Store<
                AccountResultStore.Intent,
                AccountResultStore.State,
                AccountResultStore.Label,
                >,
        ): AccountResults
    }
}

@AssistedInject
internal class DefaultAccountResults(
    @Assisted
    private val store: Store<
        AccountResultStore.Intent,
        AccountResultStore.State,
        AccountResultStore.Label,
        >,
) : AccountResults {

    override val results: Flow<AccountResult> =
        store.labels.map { label ->
            when (label) {
                is AccountResultStore.Label.Posted -> label.result
            }
        }

    override fun post(result: AccountResult) {
        store.accept(AccountResultStore.Intent.Post(result))
    }

    @AssistedFactory
    internal abstract class Factory : AccountResults.Factory {

        abstract override fun create(
            store: Store<
                AccountResultStore.Intent,
                AccountResultStore.State,
                AccountResultStore.Label,
                >,
        ): DefaultAccountResults
    }
}
