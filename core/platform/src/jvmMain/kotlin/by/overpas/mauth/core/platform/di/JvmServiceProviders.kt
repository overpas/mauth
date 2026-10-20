package by.overpas.mauth.core.platform.di

import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.JvmCameraAccess
import by.overpas.mauth.core.platform.JvmSecureClipboard
import by.overpas.mauth.core.platform.SecureClipboard
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import java.awt.Toolkit

@BindingContainer
@ContributesTo(AppScope::class)
object JvmServiceProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun secureClipboard(): SecureClipboard =
        JvmSecureClipboard { Toolkit.getDefaultToolkit().systemClipboard }

    @Provides
    @SingleIn(AppScope::class)
    internal fun cameraAccess(): CameraAccess =
        JvmCameraAccess()
}
