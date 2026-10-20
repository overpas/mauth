package by.overpas.mauth.core.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.requestAccessForMediaType
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberCameraAccessRequest(onResult: (Boolean) -> Unit): () -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    return {
        AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { isGranted ->
            dispatch_async(dispatch_get_main_queue()) { currentOnResult(isGranted) }
        }
    }
}
