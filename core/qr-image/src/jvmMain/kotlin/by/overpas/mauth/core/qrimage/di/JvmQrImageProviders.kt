package by.overpas.mauth.core.qrimage.di

import by.overpas.mauth.core.qrimage.JvmQrImageReader
import by.overpas.mauth.core.qrimage.QrImageReader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo

@BindingContainer
@ContributesTo(AppScope::class)
abstract class JvmQrImageProviders {

    @Binds
    internal abstract val JvmQrImageReader.bind: QrImageReader
}
