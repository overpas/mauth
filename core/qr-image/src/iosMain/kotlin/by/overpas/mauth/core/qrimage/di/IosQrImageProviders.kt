package by.overpas.mauth.core.qrimage.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.qrimage.IosQrImageReader
import by.overpas.mauth.core.qrimage.QrImageReader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object IosQrImageProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun reader(
        @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    ): QrImageReader =
        IosQrImageReader(computationDispatcher)
}
