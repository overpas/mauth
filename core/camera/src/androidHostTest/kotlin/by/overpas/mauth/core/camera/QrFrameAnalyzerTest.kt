package by.overpas.mauth.core.camera

import kotlin.test.Test
import kotlin.test.assertEquals

class QrFrameAnalyzerTest {

    private val readCodes = mutableListOf<String>()
    private val sut = QrFrameAnalyzer(QrFrameDecoder()) { text -> readCodes += text }

    @Test
    fun codeInAPaddedFrameIsReported() {
        val image = FixtureImage("otpauth-qr.png")
        val data = image.luminance(stride = STRIDE)
        val expected = listOf("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")

        FakeImageProxy(
            width = image.width,
            height = image.height,
            stride = STRIDE,
            data = data,
        ).use { frame ->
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
