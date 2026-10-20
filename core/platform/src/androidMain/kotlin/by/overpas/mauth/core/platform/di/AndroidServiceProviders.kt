package by.overpas.mauth.core.platform.di

import android.content.Context
import by.overpas.mauth.core.platform.AndroidCameraAccess
import by.overpas.mauth.core.platform.AndroidSecureClipboard
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.SecureClipboard
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidServiceProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun secureClipboard(context: Context): SecureClipboard =
        AndroidSecureClipboard(context)

    @Provides
    @SingleIn(AppScope::class)
    internal fun cameraAccess(context: Context): CameraAccess =
        AndroidCameraAccess(context)
}
