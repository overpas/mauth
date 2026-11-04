package by.overpas.mauth.core.camera

import com.google.zxing.BinaryBitmap
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader

internal class QrFrameDecoder {

    private val reader = QRCodeReader()

    fun decode(
        luminance: ByteArray,
        width: Int,
        height: Int,
    ): Result<String> {
        val source = PlanarYUVLuminanceSource(luminance, width, height, 0, 0, width, height, false)
        return try {
            Result.success(reader.decode(BinaryBitmap(HybridBinarizer(source))).text)
        } catch (e: ReaderException) {
            Result.failure(e)
        } finally {
            reader.reset()
        }
    }
}
