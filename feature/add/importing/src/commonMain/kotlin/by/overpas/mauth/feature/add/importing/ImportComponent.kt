package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.camera.access.CameraAccessOutcome
import by.overpas.mauth.core.camera.access.CameraAccessRequests
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnResume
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

private const val QR_SCAN_REQUEST_KEY = "qr-scan"
private const val TRANSFER_SCAN_REQUEST_KEY = "transfer-scan"

interface ImportComponent :
    ImportPickComponent,
    ImportStepsComponent,
    ImportReviewComponent {

    val state: StateFlow<ImportState>

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ImportSessionStore.Intent,
                ImportSessionStore.State,
                ImportSessionStore.Label,
                >,
            cameraAccessRequests: CameraAccessRequests,
        ): ImportComponent
    }
}

@AssistedInject
internal class DefaultImportComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val sessionStore: Store<
        ImportSessionStore.Intent,
        ImportSessionStore.State,
        ImportSessionStore.Label,
        >,
    @Assisted
    private val cameraAccessRequests: CameraAccessRequests,
    private val navigator: ImportNavigator,
    private val accountResults: AccountResults,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : ImportComponent,
    ComponentContext by componentContext {

    private val backCallback = BackCallback {
        sessionStore.accept(ImportSessionStore.Intent.OnBackClick)
    }

    override val state: StateFlow<ImportState> =
        sessionStore.stateFlow
            .map(ImportSessionStore.State::toImportState)
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = ImportState(),
            )

    init {
        backHandler.register(backCallback)
        lifecycle.doOnResume {
            sessionStore.accept(ImportSessionStore.Intent.OnResume)
        }
        lifecycle.doOnCreate {
            sessionStore.labels
                .onEach(::handleSessionLabel)
                .launchIn(instanceScope)
            cameraAccessRequests.outcomes
                .onEach(::handleCameraAccessOutcome)
                .launchIn(instanceScope)
        }
    }

    private fun handleSessionLabel(label: ImportSessionStore.Label) {
        when (label) {
            ImportSessionStore.Label.Close -> {
                navigator.close()
            }

            is ImportSessionStore.Label.Imported -> {
                accountResults.post(AccountResult.Imported(label.count))
                navigator.close()
            }
        }
    }

    private fun handleCameraAccessOutcome(outcome: CameraAccessOutcome) {
        when (outcome) {
            is CameraAccessOutcome.Granted -> {
                when (outcome.requestKey) {
                    QR_SCAN_REQUEST_KEY -> navigator.navigateToScan()

                    TRANSFER_SCAN_REQUEST_KEY -> sessionStore.accept(
                        ImportSessionStore.Intent.OnCameraAccessGranted,
                    )
                }
            }

            CameraAccessOutcome.EnterManually -> {
                navigator.navigateToAddManually()
            }
        }
    }

    override fun onCloseClick() {
        navigator.close()
    }

    override fun onBackClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnBackClick)
    }

    override fun onGoogleClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnGoogleClick)
    }

    override fun onScanQrClick() {
        cameraAccessRequests.request(QR_SCAN_REQUEST_KEY)
    }

    override fun onEnterManuallyClick() {
        navigator.navigateToAddManually()
    }

    override fun onScanTransferCodesClick() {
        cameraAccessRequests.request(TRANSFER_SCAN_REQUEST_KEY)
    }

    override fun onTickClick(key: Int) {
        sessionStore.accept(ImportSessionStore.Intent.OnTickClick(key))
    }

    override fun onTickAllClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnTickAllClick)
    }

    override fun onConfirmClick() {
        sessionStore.accept(ImportSessionStore.Intent.OnImportClick)
    }

    @AssistedFactory
    internal abstract class Factory : ImportComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ImportSessionStore.Intent,
                ImportSessionStore.State,
                ImportSessionStore.Label,
                >,
            cameraAccessRequests: CameraAccessRequests,
        ): DefaultImportComponent
    }
}
