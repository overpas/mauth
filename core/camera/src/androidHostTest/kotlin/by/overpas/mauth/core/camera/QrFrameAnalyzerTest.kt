package by.overpas.mauth.core.camera

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlin.test.Test
import kotlin.test.assertEquals

class QrFrameAnalyzerTest {

    private val readCodes = mutableListOf<String>()
    private val sut = QrFrameAnalyzer(QrFrameDecoder()) { text -> readCodes += text }

    @Test
    fun codeInAPaddedFrameIsReported() {
        val text = "otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP"
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, SIDE, SIDE)
        val data = ByteArray(STRIDE * SIDE) { index ->
            val x = index % STRIDE
            val y = index / STRIDE
            if (x < SIDE && matrix[x, y]) 0 else WHITE
        }
        val expected = listOf(text)

        FakeImageProxy(width = SIDE, height = SIDE, stride = STRIDE, data = data).use { frame ->
            sut.analyze(frame)
        }

        assertEquals(expected, readCodes)
    }

    @Test
    fun blankFrameReportsNothing() {
        val data = ByteArray(SIDE * SIDE) { WHITE }
        val expected = emptyList<String>()

        FakeImageProxy(width = SIDE, height = SIDE, stride = SIDE, data = data).use { frame ->
            sut.analyze(frame)
        }

        assertEquals(expected, readCodes)
    }

    private companion object {

        const val SIDE = 200
        const val STRIDE = 224
        const val WHITE: Byte = -1
    }
}
