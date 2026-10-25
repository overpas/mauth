package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.camera.access.CameraAccessStore
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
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
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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
    ImportPermissionComponent,
    ImportScannerComponent,
    ImportReviewComponent {

    val state: StateFlow<ImportState>

    val stack: Value<ChildStack<*, Child>>

    val missingCodesSheet: Value<ChildSlot<*, MissingCodesSheet>>

    sealed interface Child {

        data object Pick : Child

        data object GoogleSteps : Child

        data object TransferScanner : Child

        data object Review : Child
    }

    fun interface Factory {

        fun create(componentContext: ComponentContext): ImportComponent
    }

    data object MissingCodesSheet
}

@AssistedInject
internal class DefaultImportComponent(
    @Assisted componentContext: ComponentContext,
    storeFactories: ImportStoreFactories,
    private val navigator: ImportNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : ImportComponent,
    ComponentContext by componentContext {

    private val stackNavigation = StackNavigation<ImportComponent.Child>()
    private val missingCodesNavigation = SlotNavigation<Unit>()

    private val sessionStore = instanceKeeper.getStore {
        storeFactories.session.create()
    }

    private val cameraAccessStore = instanceKeeper.getStore {
        storeFactories.cameraAccess.create(autoInit = true)
    }

    private val scannerBackCallback = BackCallback(isEnabled = false, priority = SCANNER_BACK_PRIORITY) {
        onStopScanningClick()
    }

    override val stack: Value<ChildStack<*, ImportComponent.Child>> =
        childStack(
            source = stackNavigation,
            serializer = null,
            initialConfiguration = ImportComponent.Child.Pick,
            handleBackButton = true,
            childFactory = { child, _ -> child },
        )

    override val missingCodesSheet: Value<ChildSlot<*, ImportComponent.MissingCodesSheet>> =
        childSlot(
            source = missingCodesNavigation,
            serializer = null,
            handleBackButton = false,
            childFactory = { _, _ -> ImportComponent.MissingCodesSheet },
        )

    override val state: StateFlow<ImportState> =
        combine(
            flow = sessionStore.stateFlow,
            flow2 = cameraAccessStore.stateFlow,
        ) { sessionState, cameraAccessState ->
            ImportState(
                cameraSheet = cameraAccessState.sheet,
                isCameraAccessRequested = cameraAccessState.isAccessRequested,
                scanner = sessionState.toScannerState(),
                review = sessionState.toReviewState(),
            )
        }
            .flowOn(computationDispatcher)
            .stateIn(instanceScope, componentSharing, ImportState())

    init {
        backHandler.register(scannerBackCallback)
        stack.subscribe(lifecycle) { childStack ->
            scannerBackCallback.isEnabled = childStack.active.instance == ImportComponent.Child.TransferScanner
        }
        lifecycle.doOnResume {
            sessionStore.accept(
                ImportSessionStore.Intent.OnResume(
                    isScannerOpen = stack.value.active.instance == ImportComponent.Child.TransferScanner,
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
            sessionStore.stateFlow
                .map { sessionState -> sessionState.isMissingCodesShown }
                .distinctUntilChanged()
                .onEach(::showMissingCodes)
                .launchIn(instanceScope)
        }
    }

    private fun handleSessionLabel(label: ImportSessionStore.Label) {
        when (label) {
            ImportSessionStore.Label.CloseScanner -> {
                stackNavigation.navigate { stack ->
                    if (stack.lastOrNull() == ImportComponent.Child.TransferScanner) stack.dropLast(1) else stack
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
                navigator.onAccountsImported(label.count)
            }
        }
    }

    private fun handleCameraAccessLabel(label: CameraAccessStore.Label) {
        when (label) {
            is CameraAccessStore.Label.AccessGranted -> {
                when (label.requestKey) {
                    QR_SCAN_REQUEST_KEY -> navigator.navigateToScan()
                    TRANSFER_SCAN_REQUEST_KEY -> stackNavigation.bringToFront(ImportComponent.Child.TransferScanner)
                }
            }

            CameraAccessStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }
        }
    }

    private fun showMissingCodes(isShown: Boolean) {
        if (isShown) {
            missingCodesNavigation.activate(Unit)
        } else {
            missingCodesNavigation.dismiss()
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

    override fun onCameraSheetDismiss() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnSheetDismiss)
    }

    override fun onUseCameraClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnUseCameraClick)
    }

    override fun onCameraAccessResult(isGranted: Boolean) {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnAccessResult(isGranted))
    }

    override fun onOpenSettingsClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnOpenSettingsClick)
    }

    override fun onCameraOffManualClick() {
        cameraAccessStore.accept(CameraAccessStore.Intent.OnEnterManuallyClick)
    }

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

        abstract override fun create(componentContext: ComponentContext): DefaultImportComponent
    }
}
