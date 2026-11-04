package by.overpas.mauth.core.qrimage.di

import android.content.Context
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.qrimage.AndroidQrImageReader
import by.overpas.mauth.core.qrimage.QrImageReader
import by.overpas.mauth.core.qrimage.ZxingQrDecoder
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidQrImageProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun reader(
        context: Context,
        decoder: ZxingQrDecoder,
        @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    ): QrImageReader =
        AndroidQrImageReader(
            contentResolver = context.contentResolver,
            decoder = decoder,
            dispatcher = computationDispatcher,
        )
}
