package by.overpas.mauth.feature.lock

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.unlock.LockScreenStore
import by.overpas.mauth.feature.lock.unlock.LockScreenStoreFactory
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnStart
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

interface LockScreenComponent {

    val state: StateFlow<LockScreenState>

    fun onUnlockClick()

    fun onPromptResult(result: DeviceAuthResult)

    fun onOpenSettingsClick()

    fun interface Factory {

        fun create(componentContext: ComponentContext): LockScreenComponent
    }
}

@AssistedInject
internal class DefaultLockScreenComponent(
    @Assisted componentContext: ComponentContext,
    storeFactory: LockScreenStoreFactory,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : LockScreenComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore { storeFactory.create() }

    override val state: StateFlow<LockScreenState> =
        store.stateFlow
            .map { storeState -> storeState.toState() }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = store.state.toState(),
            )

    init {
        backHandler.register(BackCallback(priority = BackCallback.PRIORITY_MAX) { })
        lifecycle.doOnStart {
            store.accept(LockScreenStore.Intent.OnStart)
        }
    }

    private fun LockScreenStore.State.toState(): LockScreenState =
        LockScreenState(
            isChecking = isChecking,
            hasScreenLock = hasScreenLock,
            isPromptRequested = isPromptRequested,
        )

    override fun onUnlockClick() {
        store.accept(LockScreenStore.Intent.OnUnlockClick)
    }

    override fun onPromptResult(result: DeviceAuthResult) {
        store.accept(LockScreenStore.Intent.OnPromptResult(result))
    }

    override fun onOpenSettingsClick() {
        store.accept(LockScreenStore.Intent.OnOpenSettingsClick)
    }

    @AssistedFactory
    internal abstract class Factory : LockScreenComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
        ): DefaultLockScreenComponent
    }
}
