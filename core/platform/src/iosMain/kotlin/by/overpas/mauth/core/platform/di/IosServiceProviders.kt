package by.overpas.mauth.core.platform.di

import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.IosCameraAccess
import by.overpas.mauth.core.platform.IosSecureClipboard
import by.overpas.mauth.core.platform.SecureClipboard
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object IosServiceProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun secureClipboard(): SecureClipboard =
        IosSecureClipboard()

    @Provides
    @SingleIn(AppScope::class)
    internal fun cameraAccess(): CameraAccess =
        IosCameraAccess()
}
