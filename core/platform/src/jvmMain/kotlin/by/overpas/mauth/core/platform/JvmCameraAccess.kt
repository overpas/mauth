package by.overpas.mauth.core.platform

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
internal class JvmCameraAccess : CameraAccess {

    override val isSupported: Boolean = false

    override fun status(): CameraAccessStatus =
        CameraAccessStatus.Denied

    override fun markAsked() =
        Unit

    override fun openSettings() =
        Unit
}
