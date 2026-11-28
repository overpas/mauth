package by.overpas.mauth.core.camera

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class QrFrameDecoderTest {

    private val sut = QrFrameDecoder()

    @Test
    fun qrCodeInTheFrameIsRead() {
        val image = FixtureImage("otpauth-qr.png")
        val luminance = image.luminance()
        val expected = "otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP"

        val actual = sut.decode(
            luminance = luminance,
            width = image.width,
            height = image.height,
        ).getOrNull()

        assertEquals(expected, actual)
    }

    @Test
    fun blankFrameReadsNothing() {
        val luminance = ByteArray(SIDE * SIDE) { WHITE }

        val actual = sut.decode(luminance = luminance, width = SIDE, height = SIDE).getOrNull()

        assertNull(actual)
    }

    private companion object {

        const val SIDE = 200
        const val WHITE: Byte = -1
    }
}
