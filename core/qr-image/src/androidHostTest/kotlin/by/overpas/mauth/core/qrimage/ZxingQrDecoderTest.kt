package by.overpas.mauth.core.qrimage

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ZxingQrDecoderTest {

    private val sut = ZxingQrDecoder()

    @Test
    fun qrCodeInThePixelsIsRead() {
        val image = FixtureImage("otpauth-qr.png")
        val pixels = image.pixels()
        val expected = listOf("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")

        val actual = sut.decode(pixels, image.width, image.height).getOrNull()

        assertEquals(expected, actual)
    }

    @Test
    fun qrCodeOnTransparentBackgroundIsRead() {
        val image = FixtureImage("otpauth-qr.png")
        val pixels = image.pixels()
            .map { pixel -> if (pixel and BLUE_MASK > HALF) 0 else pixel }
            .toIntArray()
        val expected = listOf("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")

        val actual = sut.decode(pixels, image.width, image.height).getOrNull()

        assertEquals(expected, actual)
    }

    @Test
    fun blankPixelsReadNothing() {
        val pixels = IntArray(SIDE * SIDE) { WHITE }

        val isFailure = sut.decode(pixels, SIDE, SIDE).isFailure

        assertTrue(isFailure)
    }

    @Test
    fun pixelsAreNotChanged() {
        val pixels = IntArray(SIDE * SIDE)
        val expected = IntArray(SIDE * SIDE)

        sut.decode(pixels, SIDE, SIDE)

        assertContentEquals(expected, pixels)
    }

    private companion object {

        const val SIDE = 200
        const val WHITE = -1
        const val BLUE_MASK = 0xFF
        const val HALF = 0x80
    }
}
