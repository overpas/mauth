package by.overpas.mauth.feature.export

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.session.ExportSessionStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.store.Store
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

interface ExportComponent :
    ExportPickComponent,
    ExportChooseComponent,
    ExportWarningComponent,
    ExportCodesComponent {

    val state: StateFlow<ExportState>

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ExportSessionStore.Intent,
                ExportSessionStore.State,
                ExportSessionStore.Label,
                >,
        ): ExportComponent
    }
}

@AssistedInject
internal class DefaultExportComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val sessionStore: Store<
        ExportSessionStore.Intent,
        ExportSessionStore.State,
        ExportSessionStore.Label,
        >,
    private val navigator: ExportNavigator,
    private val encoder: GoogleMigrationEncoder,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : ExportComponent,
    ComponentContext by componentContext {

    private val backCallback = BackCallback(isEnabled = false) {
        sessionStore.accept(ExportSessionStore.Intent.OnBackClick)
    }

    override val state: StateFlow<ExportState> =
        sessionStore.stateFlow
            .map { sessionState -> sessionState.toExportState(encoder) }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = ExportState(),
            )

    init {
        backHandler.register(backCallback)
        lifecycle.doOnCreate {
            sessionStore.labels
                .onEach(::handleSessionLabel)
                .launchIn(instanceScope)
            sessionStore.stateFlow
                .onEach { sessionState ->
                    backCallback.isEnabled =
                        sessionState.isWarningShown ||
                        sessionState.step != ExportSessionStore.Step.Pick
                }
                .launchIn(instanceScope)
        }
    }

    private fun handleSessionLabel(label: ExportSessionStore.Label) {
        when (label) {
            ExportSessionStore.Label.Close -> navigator.close()
        }
    }

    override fun onCloseClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnCloseClick)
    }

    override fun onTransferCodesClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnTransferCodesClick)
    }

    override fun onSingleCodesClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnSingleCodesClick)
    }

    override fun onBackClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnBackClick)
    }

    override fun onTickClick(id: String) {
        sessionStore.accept(ExportSessionStore.Intent.OnTickClick(id))
    }

    override fun onTickAllClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnTickAllClick)
    }

    override fun onShowCodesClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnShowCodesClick)
    }

    override fun onConfirmClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnConfirmWarningClick)
    }

    override fun onCancelClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnCancelWarningClick)
    }

    override fun onPreviousClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnPreviousClick)
    }

    override fun onNextClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnNextClick)
    }

    override fun onDoneClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnDoneClick)
    }

    @AssistedFactory
    internal abstract class Factory : ExportComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ExportSessionStore.Intent,
                ExportSessionStore.State,
                ExportSessionStore.Label,
                >,
        ): DefaultExportComponent
    }
}
