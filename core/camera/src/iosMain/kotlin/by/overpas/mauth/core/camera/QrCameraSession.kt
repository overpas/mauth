package by.overpas.mauth.core.camera

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureMetadataOutput
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureTorchModeOff
import platform.AVFoundation.AVCaptureTorchModeOn
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVMetadataObjectTypeQRCode
import platform.AVFoundation.hasTorch
import platform.AVFoundation.torchMode
import platform.darwin.DISPATCH_QUEUE_PRIORITY_DEFAULT
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_global_queue
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
internal class QrCameraSession(onCodeRead: (String) -> Unit) {

    private val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo)
    private val delegate = QrMetadataDelegate(onCodeRead)

    val session = AVCaptureSession()

    val hasTorch: Boolean
        get() = device?.hasTorch == true

    fun configure(): Boolean {
        val input = device?.let { AVCaptureDeviceInput.deviceInputWithDevice(it, error = null) }
        val output = AVCaptureMetadataOutput()
        val isConfigured = input != null &&
            session.canAddInput(input) &&
            session.canAddOutput(output)
        if (isConfigured) {
            session.addInput(input)
            session.addOutput(output)
            output.setMetadataObjectsDelegate(delegate, dispatch_get_main_queue())
            output.metadataObjectTypes = listOf(AVMetadataObjectTypeQRCode)
        }
        return isConfigured
    }

    fun start() {
        dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT.toLong(), 0u)) {
            session.startRunning()
        }
    }

    fun stop() {
        setTorch(isOn = false)
        dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT.toLong(), 0u)) {
            session.stopRunning()
        }
    }

    fun setTorch(isOn: Boolean) {
        val torchDevice = device?.takeIf { it.hasTorch }
        if (torchDevice != null && torchDevice.lockForConfiguration(null)) {
            torchDevice.torchMode = if (isOn) AVCaptureTorchModeOn else AVCaptureTorchModeOff
            torchDevice.unlockForConfiguration()
        }
    }
}
