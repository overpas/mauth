package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore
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

interface ImportScannerComponent {

    val state: StateFlow<ImportScannerState>

    fun onCodeRead(text: String)

    fun onTorchClick()

    fun onTorchAvailabilityChange(isAvailable: Boolean)

    fun onCameraError()

    fun onStopScanningClick()

    fun onScanMissingClick()

    fun onReviewFoundClick()

    fun onCancelClick()

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ImportSessionStore.Intent,
                ImportSessionStore.State,
                ImportSessionStore.Label,
                >,
        ): ImportScannerComponent
    }
}

@AssistedInject
internal class DefaultImportScannerComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val sessionStore: Store<
        ImportSessionStore.Intent,
        ImportSessionStore.State,
        ImportSessionStore.Label,
        >,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : ImportScannerComponent,
    ComponentContext by componentContext {

    override val state: StateFlow<ImportScannerState> =
        sessionStore.stateFlow
            .map { sessionState -> sessionState.toScannerState() }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = ImportScannerState(),
            )

    override fun onCodeRead(text: String) {
        sessionStore.accept(ImportSessionStore.Intent.OnCodeRead(text))
    }

    override fun onTorchClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnTorchClick)
    }

    override fun onTorchAvailabilityChange(isAvailable: Boolean) {
        sessionStore.accept(ImportSessionStore.Intent.OnTorchAvailabilityChange(isAvailable))
    }

    override fun onCameraError() {
        sessionStore.accept(ImportSessionStore.Intent.OnCameraError)
    }

    override fun onStopScanningClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnStopScanning)
    }

    override fun onScanMissingClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnScanMissingClick)
    }

    override fun onReviewFoundClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnReviewFoundClick)
    }

    override fun onCancelClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnCancelImportClick)
    }

    @AssistedFactory
    internal abstract class Factory : ImportScannerComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ImportSessionStore.Intent,
                ImportSessionStore.State,
                ImportSessionStore.Label,
                >,
        ): DefaultImportScannerComponent
    }
}
