package by.overpas.mauth.core.platform

interface CameraAccess {

    val isSupported: Boolean

    fun status(): CameraAccessStatus

    fun markAsked()

    fun openSettings()
}
