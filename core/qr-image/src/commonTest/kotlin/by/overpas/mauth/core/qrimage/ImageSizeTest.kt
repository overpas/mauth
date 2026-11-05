package by.overpas.mauth.core.qrimage

import kotlin.test.Test
import kotlin.test.assertEquals

class ImageSizeTest {

    @Test
    fun `wide image gets the longest side of the limit and keeps the ratio`() {
        val sut = ImageSize(width = 6000, height = 3000)
        val expected = ImageSize(width = 2048, height = 1024)

        val actual = sut.fitted()

        assertEquals(expected, actual)
    }

    @Test
    fun `tall image gets the longest side of the limit and keeps the ratio`() {
        val sut = ImageSize(width = 1500, height = 4096)
        val expected = ImageSize(width = 750, height = 2048)

        val actual = sut.fitted()

        assertEquals(expected, actual)
    }

    @Test
    fun `image at the limit keeps its size`() {
        val sut = ImageSize(width = 2048, height = 1000)
        val expected = ImageSize(width = 2048, height = 1000)

        val actual = sut.fitted()

        assertEquals(expected, actual)
    }

    @Test
    fun `smaller image keeps its size`() {
        val sut = ImageSize(width = 300, height = 200)
        val expected = ImageSize(width = 300, height = 200)

        val actual = sut.fitted()

        assertEquals(expected, actual)
    }

    @Test
    fun `very thin image keeps at least one pixel on the short side`() {
        val sut = ImageSize(width = 100_000, height = 1)
        val expected = ImageSize(width = 2048, height = 1)

        val actual = sut.fitted()

        assertEquals(expected, actual)
    }
}
