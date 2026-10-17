package by.overpas.mauth.core.platform

internal class JvmCameraAccess : CameraAccess {

    override val isSupported: Boolean = false

    override fun status(): CameraAccessStatus =
        CameraAccessStatus.Denied

    override fun markAsked() =
        Unit

    override fun openSettings() =
        Unit
}
