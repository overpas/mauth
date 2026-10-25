package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.CameraAccessStatus

class FakeCameraAccess(
    var currentStatus: CameraAccessStatus = CameraAccessStatus.Granted,
    override val isSupported: Boolean = true,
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
