package by.overpas.mauth.core.qrimage

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Inject
@SingleIn(AppScope::class)
internal class JvmQrImageReader(
    private val decoder: SkiaImageDecoder,
    @ComputationDispatcher private val dispatcher: CoroutineDispatcher,
) : QrImageReader {

    override suspend fun read(image: PickedImage): QrImageReadResult =
        withContext(dispatcher) {
            (image as? JvmPickedImage)?.readBytes()?.getOrNull()?.let(decoder::decode)
                ?: QrImageReadResult.Unreadable
        }
}
