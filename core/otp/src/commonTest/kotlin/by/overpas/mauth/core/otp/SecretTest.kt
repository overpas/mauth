package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class SecretTest {

    @Test
    fun `secrets built from equal bytes are equal`() {
        val sut = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2, 3))

        val areEqual = sut == another

        assertTrue(areEqual)
    }

    @Test
    fun `secrets built from equal bytes share a hash code`() {
        val sut = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2, 3))

        val hasSameHashCode = sut.hashCode() == another.hashCode()

        assertTrue(hasSameHashCode)
    }

    @Test
    fun `secrets built from different bytes are not equal`() {
        val sut = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2, 4))

        val areEqual = sut == another

        assertFalse(areEqual)
    }

    @Test
    fun `secrets of different length are not equal`() {
        val sut = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2))

        val areEqual = sut == another

        assertFalse(areEqual)
    }

    @Test
    fun `a secret gives its bytes back`() {
        val expected = byteArrayOf(1, 2, 3)
        val sut = Secret(byteArrayOf(1, 2, 3))

        val actual = sut.bytes()

        assertContentEquals(expected, actual)
    }

    @Test
    fun `changing the array given to a secret leaves it unchanged`() {
        val expected = byteArrayOf(1, 2, 3)
        val bytes = byteArrayOf(1, 2, 3)
        val sut = Secret(bytes)

        bytes[0] = 9
        val actual = sut.bytes()

        assertContentEquals(expected, actual)
    }

    @Test
    fun `changing the array a secret gives back leaves it unchanged`() {
        val expected = byteArrayOf(1, 2, 3)
        val sut = Secret(byteArrayOf(1, 2, 3))

        sut.bytes()[0] = 9
        val actual = sut.bytes()

        assertContentEquals(expected, actual)
    }

    @Test
    fun `the text form of a secret holds none of its bytes`() {
        val sut = Secret(byteArrayOf(11, 22, 33))

        val text = sut.toString()

        assertEquals("Secret(redacted)", text)
    }

    @Test
    fun `the text form of a secret does not follow its bytes`() {
        val sut = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(9, 8, 7))

        val hasSameText = sut.toString() == another.toString()

        assertTrue(hasSameText)
    }

    @Test
    fun `the text form of a hotp config holds none of the secret bytes`() {
        val sut = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(101, 102, 103)),
            counter = 0L,
        )

        val text = sut.toString()
        val isRedacted = text.contains("Secret(redacted)")

        assertTrue(isRedacted)
    }

    @Test
    fun `the text form of a totp config holds none of the secret bytes`() {
        val sut = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(101, 102, 103)),
            period = 30.seconds,
        )

        val text = sut.toString()
        val isRedacted = text.contains("Secret(redacted)")

        assertTrue(isRedacted)
    }
}
