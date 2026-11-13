package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.camera.rememberCameraAccessRequest
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportState
import by.overpas.mauth.feature.add.importing.ui.camera.CameraActions
import by.overpas.mauth.feature.add.importing.ui.camera.CameraUi
import by.overpas.mauth.feature.add.importing.ui.missing.MissingCodesActions
import by.overpas.mauth.feature.add.importing.ui.missing.MissingCodesSheet
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickActions
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickContent
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewActions
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewContent
import by.overpas.mauth.feature.add.importing.ui.scanner.ImportScannerActions
import by.overpas.mauth.feature.add.importing.ui.scanner.ImportScannerContent
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsActions
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsContent
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

@Composable
fun ImportUi(
    component: ImportComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val requestCameraAccess = rememberCameraAccessRequest(
        onResult = component::onCameraAccessResult,
    )
    LaunchedEffect(state.isCameraAccessRequested) {
        if (state.isCameraAccessRequested) {
            requestCameraAccess()
        }
    }
    val actions = remember(component) {
        ImportActions(
            pick = ImportPickActions(
                onCloseClick = component::onCloseClick,
                onGoogleClick = component::onGoogleClick,
                onScanQrClick = component::onScanQrClick,
                onEnterManuallyClick = component::onEnterManuallyClick,
            ),
            steps = ImportStepsActions(
                onBackClick = component::onBackClick,
                onScanClick = component::onScanTransferCodesClick,
            ),
            scanner = ImportScannerActions(
                onCodeRead = component::onCodeRead,
                onTorchClick = component::onTorchClick,
                onTorchAvailabilityChange = component::onTorchAvailabilityChange,
                onCameraError = component::onCameraError,
                onCloseClick = component::onStopScanningClick,
            ),
            review = ImportReviewActions(
                onBackClick = component::onBackClick,
                onTickClick = component::onTickClick,
                onTickAllClick = component::onTickAllClick,
                onImportClick = component::onConfirmClick,
            ),
            camera = CameraActions(
                onDismiss = component::onCameraAccessStepDismiss,
                onUseCameraClick = component::onUseCameraClick,
                onEnterManuallyClick = component::onCameraOffManualClick,
                onOpenSettingsClick = component::onOpenSettingsClick,
            ),
            missingCodes = MissingCodesActions(
                onScanClick = component::onScanMissingClick,
                onReviewClick = component::onReviewFoundClick,
                onCancelClick = component::onCancelClick,
            ),
        )
    }
    ImportContent(
        state = state,
        stack = component.stack,
        actions = actions,
        modifier = modifier,
    )
}

@Composable
private fun ImportContent(
    state: ImportState,
    stack: Value<ChildStack<*, ImportComponent.Child>>,
    actions: ImportActions,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = stack,
        modifier = modifier,
    ) { createdChild ->
        when (createdChild.instance) {
            ImportComponent.Child.Pick -> ImportPickContent(
                actions = actions.pick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.GoogleSteps -> ImportStepsContent(
                actions = actions.steps,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.TransferScanner -> ImportScannerContent(
                state = state.scanner,
                actions = actions.scanner,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.Review -> ImportReviewContent(
                state = state.review,
                actions = actions.review,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
    CameraUi(
        step = state.cameraAccessStep,
        actions = actions.camera,
    )
    if (state.isMissingCodesShown) {
        MissingCodesSheet(
            scanner = state.scanner,
            actions = actions.missingCodes,
        )
    }
}
