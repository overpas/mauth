package by.overpas.mauth.core.qrimage

import org.jetbrains.skia.ImageInfo

internal object TwoSidedImage {

    private const val WIDTH = 400
    private const val HEIGHT = 200
    private const val BYTES_PER_PIXEL = 4
    private const val OPAQUE: Byte = -1

    const val ROW_BYTES = WIDTH * BYTES_PER_PIXEL

    val info: ImageInfo = ImageInfo.makeN32Premul(WIDTH, HEIGHT)

    fun bytes(): ByteArray =
        ByteArray(HEIGHT * ROW_BYTES) { index ->
            val pixel = index / BYTES_PER_PIXEL
            val isRightSide = pixel % WIDTH >= WIDTH / 2
            val isAlpha = index % BYTES_PER_PIXEL == BYTES_PER_PIXEL - 1
            if (isRightSide || isAlpha) OPAQUE else 0
        }
}
