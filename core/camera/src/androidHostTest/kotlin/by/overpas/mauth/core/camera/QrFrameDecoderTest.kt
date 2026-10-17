package by.overpas.mauth.core.camera

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class QrFrameDecoderTest {

    private val sut = QrFrameDecoder()

    @Test
    fun qrCodeInTheFrameIsRead() {
        val text = "otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP"
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, SIDE, SIDE)
        val luminance = ByteArray(SIDE * SIDE) { index ->
            if (matrix[index % SIDE, index / SIDE]) 0 else WHITE
        }

        val actual = sut.decode(luminance, SIDE, SIDE)

        assertEquals(text, actual)
    }

    @Test
    fun blankFrameReadsNothing() {
        val luminance = ByteArray(SIDE * SIDE) { WHITE }

        val actual = sut.decode(luminance, SIDE, SIDE)

        assertNull(actual)
    }

    private companion object {

        const val SIDE = 200
        const val WHITE: Byte = -1
    }
}
