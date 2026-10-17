package by.overpas.mauth.core.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun QrCameraPreview(
    isTorchOn: Boolean,
    onCodeRead: (String) -> Unit,
    onTorchAvailabilityChange: (Boolean) -> Unit,
    onCameraError: () -> Unit,
    modifier: Modifier,
) {
    val currentOnCodeRead by rememberUpdatedState(onCodeRead)
    val currentOnTorchAvailabilityChange by rememberUpdatedState(onTorchAvailabilityChange)
    val currentOnCameraError by rememberUpdatedState(onCameraError)
    val camera = remember { QrCameraSession { text -> currentOnCodeRead(text) } }
    val previewLayer = remember(camera) {
        AVCaptureVideoPreviewLayer.layerWithSession(camera.session).apply {
            videoGravity = AVLayerVideoGravityResizeAspectFill
        }
    }
    val isConfigured = remember(camera) { camera.configure() }
    if (isConfigured) {
        UIKitView(
            factory = { PreviewLayerView(previewLayer) },
            modifier = modifier,
        )
    }
    DisposableEffect(camera) {
        if (isConfigured) {
            camera.start()
            currentOnTorchAvailabilityChange(camera.hasTorch)
        } else {
            currentOnCameraError()
        }
        onDispose { camera.stop() }
    }
    LaunchedEffect(camera, isTorchOn) {
        camera.setTorch(isTorchOn)
    }
}
