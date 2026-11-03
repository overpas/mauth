package by.overpas.mauth.core.qrimage

import android.content.ContentResolver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class AndroidQrImageReader(
    private val contentResolver: ContentResolver,
    private val decoder: ZxingQrDecoder,
    private val dispatcher: CoroutineDispatcher,
) : QrImageReader {

    override suspend fun read(image: PickedImage): QrImageReadResult =
        withContext(dispatcher) {
            val bitmap = (image as? AndroidPickedImage)
                ?.let { picked -> contentResolver.decodeSampledBitmap(picked.uri).getOrNull() }
            if (bitmap == null) {
                QrImageReadResult.Unreadable
            } else {
                val pixels = IntArray(bitmap.width * bitmap.height)
                bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                val texts = decoder.decode(pixels, bitmap.width, bitmap.height).getOrDefault(emptyList())
                bitmap.recycle()
                if (texts.isEmpty()) QrImageReadResult.NoCode else QrImageReadResult.Codes(texts)
            }
        }
}
