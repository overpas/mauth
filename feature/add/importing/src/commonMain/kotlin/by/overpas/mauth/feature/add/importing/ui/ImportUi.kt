package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.camera.access.CameraAccessSheetTags
import by.overpas.mauth.core.camera.access.CameraAccessSheets
import by.overpas.mauth.core.camera.rememberCameraAccessRequest
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportState
import by.overpas.mauth.feature.add.importing.ui.missing.MissingCodesSheet
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickContent
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewContent
import by.overpas.mauth.feature.add.importing.ui.scanner.ImportScannerContent
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsContent
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

@Composable
fun ImportUi(
    component: ImportComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val missingCodesSheet by component.missingCodesSheet.subscribeAsState()
    val requestCameraAccess = rememberCameraAccessRequest(onResult = component::onCameraAccessResult)
    LaunchedEffect(state.isCameraAccessRequested) {
        if (state.isCameraAccessRequested) {
            requestCameraAccess()
        }
    }
    ImportContent(
        state = state,
        stack = component.stack,
        isMissingCodesSheetShown = missingCodesSheet.child != null,
        onCloseClick = component::onCloseClick,
        onGoogleClick = component::onGoogleClick,
        onScanQrClick = component::onScanQrClick,
        onEnterManuallyClick = component::onEnterManuallyClick,
        onBackClick = component::onBackClick,
        onScanTransferCodesClick = component::onScanTransferCodesClick,
        onCodeRead = component::onCodeRead,
        onTorchClick = component::onTorchClick,
        onTorchAvailabilityChange = component::onTorchAvailabilityChange,
        onCameraError = component::onCameraError,
        onStopScanningClick = component::onStopScanningClick,
        onTickClick = component::onTickClick,
        onTickAllClick = component::onTickAllClick,
        onConfirmClick = component::onConfirmClick,
        onCameraSheetDismiss = component::onCameraSheetDismiss,
        onUseCameraClick = component::onUseCameraClick,
        onCameraOffManualClick = component::onCameraOffManualClick,
        onOpenSettingsClick = component::onOpenSettingsClick,
        onScanMissingClick = component::onScanMissingClick,
        onReviewFoundClick = component::onReviewFoundClick,
        onCancelClick = component::onCancelClick,
        modifier = modifier,
    )
}

@Composable
private fun ImportContent(
    state: ImportState,
    stack: Value<ChildStack<*, ImportComponent.Child>>,
    isMissingCodesSheetShown: Boolean,
    onCloseClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onScanQrClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onBackClick: () -> Unit,
    onScanTransferCodesClick: () -> Unit,
    onCodeRead: (String) -> Unit,
    onTorchClick: () -> Unit,
    onTorchAvailabilityChange: (Boolean) -> Unit,
    onCameraError: () -> Unit,
    onStopScanningClick: () -> Unit,
    onTickClick: (Int) -> Unit,
    onTickAllClick: () -> Unit,
    onConfirmClick: () -> Unit,
    onCameraSheetDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onCameraOffManualClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onScanMissingClick: () -> Unit,
    onReviewFoundClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = stack,
        modifier = modifier,
    ) { createdChild ->
        when (createdChild.instance) {
            ImportComponent.Child.Pick -> ImportPickContent(
                onCloseClick = onCloseClick,
                onGoogleClick = onGoogleClick,
                onScanQrClick = onScanQrClick,
                onEnterManuallyClick = onEnterManuallyClick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.GoogleSteps -> ImportStepsContent(
                onBackClick = onBackClick,
                onScanClick = onScanTransferCodesClick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.TransferScanner -> ImportScannerContent(
                state = state.scanner,
                onCodeRead = onCodeRead,
                onTorchClick = onTorchClick,
                onTorchAvailabilityChange = onTorchAvailabilityChange,
                onCameraError = onCameraError,
                onCloseClick = onStopScanningClick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.Review -> ImportReviewContent(
                state = state.review,
                onBackClick = onBackClick,
                onTickClick = onTickClick,
                onTickAllClick = onTickAllClick,
                onImportClick = onConfirmClick,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
    CameraAccessSheets(
        sheet = state.cameraSheet,
        tags = CameraAccessSheetTags(
            rationaleTitle = ImportTags.CAMERA_RATIONALE_TITLE,
            rationaleMessage = ImportTags.CAMERA_RATIONALE_MESSAGE,
            rationaleNote = ImportTags.CAMERA_RATIONALE_NOTE,
            rationaleDismissButton = ImportTags.CAMERA_RATIONALE_DISMISS_BUTTON,
            rationaleConfirmButton = ImportTags.CAMERA_RATIONALE_CONFIRM_BUTTON,
            offTitle = ImportTags.CAMERA_OFF_TITLE,
            offMessage = ImportTags.CAMERA_OFF_MESSAGE,
            offManualButton = ImportTags.CAMERA_OFF_MANUAL_BUTTON,
            offSettingsButton = ImportTags.CAMERA_OFF_SETTINGS_BUTTON,
        ),
        onDismiss = onCameraSheetDismiss,
        onUseCameraClick = onUseCameraClick,
        onEnterManuallyClick = onCameraOffManualClick,
        onOpenSettingsClick = onOpenSettingsClick,
    )
    if (isMissingCodesSheetShown) {
        MissingCodesSheet(
            scanner = state.scanner,
            onScanClick = onScanMissingClick,
            onReviewClick = onReviewFoundClick,
            onCancelClick = onCancelClick,
        )
    }
}
