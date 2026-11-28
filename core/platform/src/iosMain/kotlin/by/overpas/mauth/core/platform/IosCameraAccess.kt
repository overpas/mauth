package by.overpas.mauth.core.platform

import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

internal class IosCameraAccess : CameraAccess {

    override val isSupported: Boolean = true

    override fun status(): CameraAccessStatus =
        when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
            AVAuthorizationStatusAuthorized -> CameraAccessStatus.Granted
            AVAuthorizationStatusNotDetermined -> CameraAccessStatus.NotAsked
            else -> CameraAccessStatus.Denied
        }

    override fun markAsked() =
        Unit

    override fun openSettings() {
        NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let { url ->
            UIApplication.sharedApplication.openURL(
                url,
                options = emptyMap<Any?, Any?>(),
                completionHandler = null,
            )
        }
    }
}
