package by.overpas.mauth.core.qrimage.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.qrimage.JvmQrImageReader
import by.overpas.mauth.core.qrimage.QrImageReader
import by.overpas.mauth.core.qrimage.SkiaImageDecoder
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object JvmQrImageProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun reader(
        decoder: SkiaImageDecoder,
        @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    ): QrImageReader =
        JvmQrImageReader(
            decoder = decoder,
            dispatcher = computationDispatcher,
        )
}
