package by.overpas.mauth.core.platform.di

import by.overpas.mauth.core.platform.AndroidCameraAccess
import by.overpas.mauth.core.platform.AndroidSecureClipboard
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.SecureClipboard
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo

@BindingContainer
@ContributesTo(AppScope::class)
abstract class AndroidServiceProviders {

    @Binds
    internal abstract val AndroidSecureClipboard.bind: SecureClipboard

    @Binds
    internal abstract val AndroidCameraAccess.bind: CameraAccess
}
