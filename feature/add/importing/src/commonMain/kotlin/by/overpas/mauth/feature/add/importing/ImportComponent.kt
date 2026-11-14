package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.camera.access.CameraAccessStore
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.navigate
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.subscribe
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
private const val SCANNER_BACK_PRIORITY = 1

interface ImportComponent :
    ImportPickComponent,
    ImportStepsComponent,
    ImportReviewComponent {

    val state: StateFlow<ImportState>

    val stack: Value<ChildStack<*, Child>>

    sealed interface Child {

        data object Pick : Child

        data object GoogleSteps : Child

        data object TransferScanner : Child

        data object Review : Child
    }

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ImportSessionStore.Intent,
                ImportSessionStore.State,
                ImportSessionStore.Label,
                >,
            cameraAccessStore: Store<
                CameraAccessStore.Intent,
                CameraAccessStore.State,
                CameraAccessStore.Label,
                >,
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
    private val cameraAccessStore: Store<
        CameraAccessStore.Intent,
        CameraAccessStore.State,
        CameraAccessStore.Label,
        >,
    private val navigator: ImportNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : ImportComponent,
    ComponentContext by componentContext {

    private val stackNavigation = StackNavigation<ImportComponent.Child>()

    private val scannerBackCallback = BackCallback(
        isEnabled = false,
        priority = SCANNER_BACK_PRIORITY,
    ) {
        sessionStore.accept(ImportSessionStore.Intent.OnStopScanning)
    }

    override val stack: Value<ChildStack<*, ImportComponent.Child>> =
        childStack(
            source = stackNavigation,
            serializer = null,
            initialConfiguration = ImportComponent.Child.Pick,
            handleBackButton = true,
            childFactory = { child, _ -> child },
        )

    override val state: StateFlow<ImportState> =
        sessionStore.stateFlow
            .map { sessionState ->
                ImportState(review = sessionState.toReviewState())
            }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = ImportState(),
            )

    init {
        backHandler.register(scannerBackCallback)
        stack.subscribe(lifecycle) { childStack ->
            scannerBackCallback.isEnabled =
                childStack.active.instance == ImportComponent.Child.TransferScanner
        }
        lifecycle.doOnResume {
            sessionStore.accept(
                ImportSessionStore.Intent.OnResume(
                    isScannerOpen = stack.value.active.instance ==
                        ImportComponent.Child.TransferScanner,
                ),
            )
        }
        lifecycle.doOnCreate {
            sessionStore.labels
                .onEach(::handleSessionLabel)
                .launchIn(instanceScope)
            cameraAccessStore.labels
                .onEach(::handleCameraAccessLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleSessionLabel(label: ImportSessionStore.Label) {
        when (label) {
            ImportSessionStore.Label.CloseScanner -> {
                stackNavigation.navigate { stack ->
                    if (stack.lastOrNull() == ImportComponent.Child.TransferScanner) {
                        stack.dropLast(1)
                    } else {
                        stack
                    }
                }
            }

            ImportSessionStore.Label.OpenReview -> {
                stackNavigation.navigate { stack ->
                    stack.filterNot { child -> child == ImportComponent.Child.TransferScanner } +
                        ImportComponent.Child.Review
                }
            }

            ImportSessionStore.Label.Close -> {
                navigator.close()
            }

            is ImportSessionStore.Label.Imported -> {
                navigator.onImported(label.count)
            }
        }
    }

    private fun handleCameraAccessLabel(label: CameraAccessStore.Label) {
        when (label) {
            is CameraAccessStore.Label.AccessGranted -> {
                when (label.requestKey) {
                    QR_SCAN_REQUEST_KEY -> navigator.navigateToScan()

                    TRANSFER_SCAN_REQUEST_KEY -> stackNavigation.bringToFront(
                        ImportComponent.Child.TransferScanner,
                    )
                }
            }

            CameraAccessStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }
        }
    }

    override fun onCloseClick() {
        navigator.close()
    }

    override fun onBackClick() {
        stackNavigation.pop()
    }

    override fun onGoogleClick() {
        stackNavigation.bringToFront(ImportComponent.Child.GoogleSteps)
    }

    override fun onScanQrClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnScanClick(QR_SCAN_REQUEST_KEY))
    }

    override fun onEnterManuallyClick() {
        navigator.navigateToAddManually()
    }

    override fun onScanTransferCodesClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnScanClick(TRANSFER_SCAN_REQUEST_KEY))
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
            cameraAccessStore: Store<
                CameraAccessStore.Intent,
                CameraAccessStore.State,
                CameraAccessStore.Label,
                >,
        ): DefaultImportComponent
    }
}
