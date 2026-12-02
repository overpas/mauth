package by.overpas.mauth.core.lock.confirmation

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

interface ConfirmationComponent {

    val state: StateFlow<ConfirmationState>

    fun onPromptResult(result: DeviceAuthResult)

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            store: Store<
                ConfirmationStore.Intent,
                ConfirmationStore.State,
                ConfirmationStore.Label,
                >,
        ): ConfirmationComponent
    }
}

@AssistedInject
internal class DefaultConfirmationComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val store: Store<
        ConfirmationStore.Intent,
        ConfirmationStore.State,
        ConfirmationStore.Label,
        >,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : ConfirmationComponent,
    ComponentContext by componentContext {

    override val state: StateFlow<ConfirmationState> =
        store.stateFlow
            .map { storeState -> storeState.toState() }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = store.state.toState(),
            )

    override fun onPromptResult(result: DeviceAuthResult) {
        store.accept(ConfirmationStore.Intent.OnPromptResult(result))
    }

    private fun ConfirmationStore.State.toState(): ConfirmationState =
        ConfirmationState(isPromptRequested = requestKey != null)

    @AssistedFactory
    internal abstract class Factory : ConfirmationComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            store: Store<
                ConfirmationStore.Intent,
                ConfirmationStore.State,
                ConfirmationStore.Label,
                >,
        ): DefaultConfirmationComponent
    }
}
