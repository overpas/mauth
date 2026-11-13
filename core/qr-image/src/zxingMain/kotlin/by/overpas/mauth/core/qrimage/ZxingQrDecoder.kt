package by.overpas.mauth.core.qrimage

import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.multi.qrcode.QRCodeMultiReader
import dev.zacsweers.metro.Inject

@Inject
internal class ZxingQrDecoder {

    private val reader = QRCodeMultiReader()
    private val hints = mapOf(DecodeHintType.TRY_HARDER to true)

    fun decode(
        pixels: IntArray,
        width: Int,
        height: Int,
    ): QrImageReadResult {
        val source = RGBLuminanceSource(width, height, pixels.flattenedOnWhite())
        val texts = runCatching {
            reader.decodeMultiple(
                BinaryBitmap(HybridBinarizer(source)),
                hints,
            ).map { result -> result.text }
        }.getOrDefault(emptyList())
        return if (texts.isEmpty()) QrImageReadResult.NoCode else QrImageReadResult.Codes(texts)
    }
}
