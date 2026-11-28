package by.overpas.mauth.core.qrimage

import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class JvmQrImageReaderTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val sut = JvmQrImageReader(
        decoder = SkiaImageDecoder(ZxingQrDecoder()),
        dispatcher = testDispatcher,
    )

    @Test
    fun `png with a qr code is read`() =
        runTest(testDispatcher) {
            val image = JvmPickedImage(
                PlatformFile(File(checkNotNull(javaClass.getResource("/otpauth-qr.png")).toURI())),
            )
            val expected = QrImageReadResult.Codes(
                listOf("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP"),
            )

            val actual = sut.read(image)

            assertEquals(expected, actual)
        }

    @Test
    fun `png larger than the limit with a qr code is read`() =
        runTest(testDispatcher) {
            val image = JvmPickedImage(
                PlatformFile(File(checkNotNull(javaClass.getResource("/large-qr.png")).toURI())),
            )
            val expected = QrImageReadResult.Codes(
                listOf("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP"),
            )

            val actual = sut.read(image)

            assertEquals(expected, actual)
        }

    @Test
    fun `webp with a qr code is read`() =
        runTest(testDispatcher) {
            val image = JvmPickedImage(
                PlatformFile(File(checkNotNull(javaClass.getResource("/otpauth-qr.webp")).toURI())),
            )
            val expected = QrImageReadResult.Codes(
                listOf("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP"),
            )

            val actual = sut.read(image)

            assertEquals(expected, actual)
        }

    @Test
    fun `image with two qr codes gives both texts`() =
        runTest(testDispatcher) {
            val image = JvmPickedImage(
                PlatformFile(File(checkNotNull(javaClass.getResource("/two-codes.png")).toURI())),
            )
            val expected = setOf(
                "otpauth://totp/First:one?secret=JBSWY3DPEHPK3PXP&issuer=First",
                "otpauth://totp/Second:two?secret=GEZDGNBVGY3TQOJQ&issuer=Second",
            )

            val actual = (sut.read(image) as QrImageReadResult.Codes).texts.toSet()

            assertEquals(expected, actual)
        }

    @Test
    fun `blank image has no code`() =
        runTest(testDispatcher) {
            val image = JvmPickedImage(
                PlatformFile(File(checkNotNull(javaClass.getResource("/blank.png")).toURI())),
            )
            val expected = QrImageReadResult.NoCode

            val actual = sut.read(image)

            assertEquals(expected, actual)
        }

    @Test
    fun `text file is unreadable`() =
        runTest(testDispatcher) {
            val image = JvmPickedImage(
                PlatformFile(
                    File(checkNotNull(javaClass.getResource("/not-an-image.txt")).toURI()),
                ),
            )
            val expected = QrImageReadResult.Unreadable

            val actual = sut.read(image)

            assertEquals(expected, actual)
        }

    @Test
    fun `missing file is unreadable`() =
        runTest(testDispatcher) {
            val image = JvmPickedImage(PlatformFile(File("missing-image.png")))
            val expected = QrImageReadResult.Unreadable

            val actual = sut.read(image)

            assertEquals(expected, actual)
        }

    @Test
    fun `foreign picked image is unreadable`() =
        runTest(testDispatcher) {
            val image = object : PickedImage {}
            val expected = QrImageReadResult.Unreadable

            val actual = sut.read(image)

            assertEquals(expected, actual)
        }
}
