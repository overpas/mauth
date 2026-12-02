package by.overpas.mauth.feature.lock

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.arch.lifecycleScope
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStoreFactory
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnResume
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

interface AppLockSettingsComponent {

    val state: StateFlow<AppLockSettingsState>

    fun onBackClick()

    fun onSwitchClick()

    fun onPromptResult(result: DeviceAuthResult)

    fun onOpenClick()

    fun interface Factory {

        fun create(componentContext: ComponentContext): AppLockSettingsComponent
    }
}

@AssistedInject
internal class DefaultAppLockSettingsComponent(
    @Assisted componentContext: ComponentContext,
    storeFactory: AppLockSettingsStoreFactory,
    private val navigator: AppLockSettingsNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    @MainDispatcher mainDispatcher: CoroutineDispatcher,
) : AppLockSettingsComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore { storeFactory.create() }

    override val state: StateFlow<AppLockSettingsState> =
        store.stateFlow
            .map { storeState -> storeState.toState() }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = store.state.toState(),
            )

    init {
        lifecycle.doOnResume {
            store.accept(AppLockSettingsStore.Intent.OnResume)
        }
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(lifecycleScope(mainDispatcher))
        }
    }

    private fun AppLockSettingsStore.State.toState(): AppLockSettingsState =
        AppLockSettingsState(
            isOn = isOn,
            hasScreenLock = hasScreenLock,
            isPromptRequested = isPromptRequested,
        )

    private fun handleLabel(label: AppLockSettingsStore.Label) {
        when (label) {
            AppLockSettingsStore.Label.Close -> navigator.close()
        }
    }

    override fun onBackClick() {
        store.accept(AppLockSettingsStore.Intent.OnBackClick)
    }

    override fun onSwitchClick() {
        store.accept(AppLockSettingsStore.Intent.OnSwitchClick)
    }

    override fun onPromptResult(result: DeviceAuthResult) {
        store.accept(AppLockSettingsStore.Intent.OnPromptResult(result))
    }

    override fun onOpenClick() {
        store.accept(AppLockSettingsStore.Intent.OnOpenSettingsClick)
    }

    @AssistedFactory
    internal abstract class Factory : AppLockSettingsComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
        ): DefaultAppLockSettingsComponent
    }
}
