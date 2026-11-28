package by.overpas.mauth.core.qrimage

import by.overpas.mauth.core.qrimage.WhitePng.releasedSides
import kotlinx.cinterop.ExperimentalForeignApi
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalForeignApi::class)
class ImageThumbnailTest {

    private val sut = ImageThumbnail

    @Test
    fun `longest side of a large image is the limit`() {
        val data = WhitePng.data(width = 4400.0, height = 3000.0)

        val actual = sut.create(data).releasedSides()

        assertEquals(MAX_IMAGE_SIDE to 1396, actual)
    }

    @Test
    fun `small image keeps its size`() {
        val data = WhitePng.data(width = 400.0, height = 300.0)

        val actual = sut.create(data).releasedSides()

        assertEquals(400 to 300, actual)
    }
}
