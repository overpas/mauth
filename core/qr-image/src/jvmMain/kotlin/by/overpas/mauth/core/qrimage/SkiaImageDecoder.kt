package by.overpas.mauth.core.qrimage

import dev.zacsweers.metro.Inject
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.SamplingMode
import java.nio.ByteBuffer
import java.nio.ByteOrder

@Inject
internal class SkiaImageDecoder(private val decoder: ZxingQrDecoder) {

    fun decode(bytes: ByteArray): QrImageReadResult =
        runCatching {
            Image.makeFromEncoded(bytes).use { image ->
                val target = ImageSize(image.width, image.height).fitted()
                decoder.decode(
                    pixels = image.pixels(target),
                    width = target.width,
                    height = target.height,
                )
            }
        }.getOrDefault(QrImageReadResult.Unreadable)

    internal fun Image.pixels(target: ImageSize): IntArray {
        val info = ImageInfo(
            width = target.width,
            height = target.height,
            colorType = ColorType.BGRA_8888,
            alphaType = ColorAlphaType.UNPREMUL,
        )
        val raw = Bitmap().use { bitmap ->
            bitmap.allocPixels(info)
            val isCopied = if (target.width == width && target.height == height) {
                readPixels(bitmap)
            } else {
                bitmap.peekPixels()?.use { pixmap ->
                    scalePixels(dst = pixmap, samplingMode = SamplingMode.LINEAR, cache = false)
                } == true
            }
            require(isCopied) { "pixels are not copied" }
            requireNotNull(bitmap.readPixels(info)) { "pixels are not readable" }
        }
        return IntArray(target.width * target.height).also { pixels ->
            ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(pixels)
        }
    }
}
