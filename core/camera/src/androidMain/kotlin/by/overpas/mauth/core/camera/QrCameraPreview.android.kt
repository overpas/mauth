package by.overpas.mauth.core.camera

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

@Composable
actual fun QrCameraPreview(
    isTorchOn: Boolean,
    onCodeRead: (String) -> Unit,
    onTorchAvailabilityChange: (Boolean) -> Unit,
    onCameraError: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnCodeRead by rememberUpdatedState(onCodeRead)
    val currentOnTorchAvailabilityChange by rememberUpdatedState(onTorchAvailabilityChange)
    val currentOnCameraError by rememberUpdatedState(onCameraError)
    val previewView = remember { PreviewView(context) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    AndroidView(factory = { previewView }, modifier = modifier)
    DisposableEffect(lifecycleOwner) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var isDisposed = false
        providerFuture.addListener(
            {
                if (!isDisposed) {
                    runCatching {
                        val provider = providerFuture.get()
                        val preview = Preview.Builder().build()
                        preview.surfaceProvider = previewView.surfaceProvider
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                        analysis.setAnalyzer(
                            analysisExecutor,
                            QrFrameAnalyzer(QrFrameDecoder()) { text ->
                                mainExecutor.execute { currentOnCodeRead(text) }
                            },
                        )
                        provider.unbindAll()
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            analysis,
                        )
                    }.onSuccess { bound ->
                        camera = bound
                        currentOnTorchAvailabilityChange(bound.cameraInfo.hasFlashUnit())
                    }.onFailure {
                        currentOnCameraError()
                    }
                }
            },
            mainExecutor,
        )
        onDispose {
            isDisposed = true
            if (providerFuture.isDone) {
                runCatching { providerFuture.get().unbindAll() }
            }
            analysisExecutor.shutdown()
            camera = null
        }
    }
    LaunchedEffect(camera, isTorchOn) {
        camera?.run { cameraControl.enableTorch(isTorchOn) }
    }
}
