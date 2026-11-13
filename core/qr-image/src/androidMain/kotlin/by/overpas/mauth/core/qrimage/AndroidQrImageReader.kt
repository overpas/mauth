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
                ?.let { picked -> contentResolver.decodeSampledBitmap(picked.uri) }
            if (bitmap == null) {
                QrImageReadResult.Unreadable
            } else {
                val width = bitmap.width
                val height = bitmap.height
                val pixels = IntArray(width * height)
                bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
                bitmap.recycle()
                decoder.decode(pixels = pixels, width = width, height = height)
            }
        }
}
