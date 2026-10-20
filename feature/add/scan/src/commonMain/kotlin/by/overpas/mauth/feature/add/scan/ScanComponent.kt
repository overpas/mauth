package by.overpas.mauth.feature.add.scan

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.add.scan.scan.ScanStore
import by.overpas.mauth.feature.add.scan.scan.ScanStoreFactory
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnResume
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

interface ScanComponent {

    val state: StateFlow<ScanState>

    fun onCodeRead(text: String)

    fun onTorchClick()

    fun onTorchAvailabilityChange(isAvailable: Boolean)

    fun onCameraError()

    fun onEnterManuallyClick()

    fun onCloseClick()

    interface Factory {

        fun create(
            componentContext: ComponentContext,
            navigator: ScanNavigator,
        ): ScanComponent
    }
}

@AssistedInject
internal class DefaultScanComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted private val navigator: ScanNavigator,
    storeFactory: ScanStoreFactory,
) : ScanComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        storeFactory.create()
    }

    override val state: StateFlow<ScanState> = store.stateFlow
        .map { storeState ->
            ScanState(
                notice = storeState.notice,
                isTorchOn = storeState.isTorchOn,
                isTorchAvailable = storeState.isTorchAvailable,
            )
        }
        .stateIn(instanceScope, componentSharing, ScanState())

    init {
        backHandler.register(BackCallback { onCloseClick() })
        lifecycle.doOnResume {
            store.accept(ScanStore.Intent.OnResume)
        }
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: ScanStore.Label) {
        when (label) {
            is ScanStore.Label.AccountAdded -> {
                navigator.onAccountAdded(label.accountId)
            }

            ScanStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }

            ScanStore.Label.Close -> {
                navigator.close()
            }
        }
    }

    override fun onCodeRead(text: String) {
        store.accept(ScanStore.Intent.OnCodeRead(text))
    }

    override fun onTorchClick() {
        store.accept(ScanStore.Intent.OnTorchClick)
    }

    override fun onTorchAvailabilityChange(isAvailable: Boolean) {
        store.accept(ScanStore.Intent.OnTorchAvailabilityChange(isAvailable))
    }

    override fun onCameraError() {
        store.accept(ScanStore.Intent.OnCameraError)
    }

    override fun onEnterManuallyClick() {
        store.accept(ScanStore.Intent.OnEnterManuallyClick)
    }

    override fun onCloseClick() {
        store.accept(ScanStore.Intent.OnCloseClick)
    }

    @AssistedFactory
    internal abstract class Factory : ScanComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            navigator: ScanNavigator,
        ): DefaultScanComponent
    }
}
