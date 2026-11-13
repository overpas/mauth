package by.overpas.mauth.core.qrimage

import org.jetbrains.skia.Color
import org.jetbrains.skia.Image
import kotlin.test.Test
import kotlin.test.assertEquals

class ImagePixelsTest {

    private val sut = SkiaImageDecoder(ZxingQrDecoder())

    @Test
    fun `smaller copy keeps the right side of the image`() {
        val target = ImageSize(width = 200, height = 100)

        val pixels = with(sut) {
            Image.makeRaster(
                imageInfo = TwoSidedImage.info,
                bytes = TwoSidedImage.bytes(),
                rowBytes = TwoSidedImage.ROW_BYTES,
            )
                .use { image -> image.pixels(target) }
        }
        val actual = pixels[target.width * RIGHT_SIDE_ROW + RIGHT_SIDE_COLUMN]

        assertEquals(Color.WHITE, actual)
    }

    private companion object {

        const val RIGHT_SIDE_ROW = 50
        const val RIGHT_SIDE_COLUMN = 160
    }
}
