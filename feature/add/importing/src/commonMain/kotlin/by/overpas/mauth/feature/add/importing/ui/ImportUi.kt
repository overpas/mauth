package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.camera.access.CameraAccessSheets
import by.overpas.mauth.core.camera.rememberCameraAccessRequest
import by.overpas.mauth.feature.add.importing.ImportComponent
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState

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
    Children(
        stack = component.stack,
        modifier = modifier,
    ) { createdChild ->
        when (createdChild.instance) {
            ImportComponent.Child.Pick -> ImportPickContent(
                onCloseClick = component::onCloseClick,
                onGoogleClick = component::onGoogleClick,
                onScanQrClick = component::onScanQrClick,
                onEnterManuallyClick = component::onEnterManuallyClick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.GoogleSteps -> ImportStepsContent(
                onBackClick = component::onBackClick,
                onScanClick = component::onScanTransferCodesClick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.TransferScanner -> ImportScannerContent(
                state = state.scanner,
                onCodeRead = component::onCodeRead,
                onTorchClick = component::onTorchClick,
                onTorchAvailabilityChange = component::onTorchAvailabilityChange,
                onCameraError = component::onCameraError,
                onCloseClick = component::onStopScanningClick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.Review -> ImportReviewContent(
                state = state.review,
                onBackClick = component::onBackClick,
                onTickClick = component::onTickClick,
                onTickAllClick = component::onTickAllClick,
                onImportClick = component::onConfirmClick,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
    CameraAccessSheets(
        sheet = state.cameraSheet,
        tags = importCameraAccessTags(),
        onDismiss = component::onCameraSheetDismiss,
        onUseCameraClick = component::onUseCameraClick,
        onEnterManuallyClick = component::onCameraOffManualClick,
        onOpenSettingsClick = component::onOpenSettingsClick,
    )
    if (missingCodesSheet.child != null) {
        MissingCodesSheet(
            scanner = state.scanner,
            onScanClick = component::onScanMissingClick,
            onReviewClick = component::onReviewFoundClick,
            onCancelClick = component::onCancelClick,
        )
    }
}
