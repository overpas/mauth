package by.overpas.mauth.core.qrimage

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class JvmQrImageReader(
    private val decoder: SkiaImageDecoder,
    private val dispatcher: CoroutineDispatcher,
) : QrImageReader {

    override suspend fun read(image: PickedImage): QrImageReadResult =
        withContext(dispatcher) {
            (image as? JvmPickedImage)?.readBytes()?.getOrNull()?.let(decoder::decode)
                ?: QrImageReadResult.Unreadable
        }
}
