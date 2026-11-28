package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.CameraAccessStatus

class FakeCameraAccess(
    var currentStatus: CameraAccessStatus = CameraAccessStatus.Granted,
    override var isSupported: Boolean = false,
) : CameraAccess {

    var askedCount: Int = 0
        private set

    var openedSettingsCount: Int = 0
        private set

    override fun status(): CameraAccessStatus =
        currentStatus

    override fun markAsked() {
        askedCount++
    }

    override fun openSettings() {
        openedSettingsCount++
    }
}
