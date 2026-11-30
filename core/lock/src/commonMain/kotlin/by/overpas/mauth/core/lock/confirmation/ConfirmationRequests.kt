package by.overpas.mauth.core.lock.confirmation

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ConfirmationRequests {

    val confirmedRequestKeys: Flow<String>

    fun request(requestKey: String)

    fun interface Factory {

        fun create(
            store: Store<
                ConfirmationStore.Intent,
                ConfirmationStore.State,
                ConfirmationStore.Label,
                >,
        ): ConfirmationRequests
    }
}

@AssistedInject
internal class DefaultConfirmationRequests(
    @Assisted
    private val store: Store<
        ConfirmationStore.Intent,
        ConfirmationStore.State,
        ConfirmationStore.Label,
        >,
) : ConfirmationRequests {

    override val confirmedRequestKeys: Flow<String> =
        store.labels.map { label ->
            when (label) {
                is ConfirmationStore.Label.Confirmed -> label.requestKey
            }
        }

    override fun request(requestKey: String) {
        store.accept(ConfirmationStore.Intent.OnRequest(requestKey))
    }

    @AssistedFactory
    internal abstract class Factory : ConfirmationRequests.Factory {

        abstract override fun create(
            store: Store<
                ConfirmationStore.Intent,
                ConfirmationStore.State,
                ConfirmationStore.Label,
                >,
        ): DefaultConfirmationRequests
    }
}
