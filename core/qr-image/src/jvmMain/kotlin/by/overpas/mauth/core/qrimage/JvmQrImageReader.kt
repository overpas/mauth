package by.overpas.mauth.core.qrimage

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class JvmQrImageReader(
    private val decoder: SkiaImageDecoder,
    private val dispatcher: CoroutineDispatcher,
) : QrImageReader {

    override suspend fun read(image: PickedImage): QrImageReadResult =
        withContext(dispatcher) {
            val texts = (image as? JvmPickedImage)?.readBytes()?.let(decoder::decode)
            when {
                texts == null -> QrImageReadResult.Unreadable
                texts.isEmpty() -> QrImageReadResult.NoCode
                else -> QrImageReadResult.Codes(texts)
            }
        }
}
