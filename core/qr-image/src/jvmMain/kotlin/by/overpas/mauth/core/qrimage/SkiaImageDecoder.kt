package by.overpas.mauth.core.qrimage

import dev.zacsweers.metro.Inject
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import java.nio.ByteBuffer
import java.nio.ByteOrder

@Inject
internal class SkiaImageDecoder(private val decoder: ZxingQrDecoder) {

    fun decode(bytes: ByteArray): List<String>? =
        try {
            Image.makeFromEncoded(bytes).use { image ->
                decoder.decode(image.pixels(), image.width, image.height)
            }
        } catch (_: IllegalArgumentException) {
            null
        }

    private fun Image.pixels(): IntArray {
        val info = ImageInfo(
            width = width,
            height = height,
            colorType = ColorType.BGRA_8888,
            alphaType = ColorAlphaType.UNPREMUL,
        )
        val raw = Bitmap().use { bitmap ->
            bitmap.allocPixels(info)
            readPixels(bitmap)
            requireNotNull(bitmap.readPixels(info)) { "pixels are not readable" }
        }
        return IntArray(width * height).also { pixels ->
            ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(pixels)
        }
    }
}
