package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class SecretTest {

    @Test
    fun `secrets built from equal bytes are equal`() {
        val one = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2, 3))

        assertEquals(one, another)
    }

    @Test
    fun `secrets built from equal bytes share a hash code`() {
        val one = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2, 3))

        val sameHashCode = one.hashCode() == another.hashCode()

        assertTrue(sameHashCode)
    }

    @Test
    fun `secrets built from different bytes are not equal`() {
        val one = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2, 4))

        assertNotEquals(one, another)
    }

    @Test
    fun `secrets of different length are not equal`() {
        val one = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(1, 2))

        assertNotEquals(one, another)
    }

    @Test
    fun `a secret gives its bytes back`() {
        val expected = byteArrayOf(1, 2, 3)
        val secret = Secret(byteArrayOf(1, 2, 3))

        val actual = secret.bytes()

        assertContentEquals(expected, actual)
    }

    @Test
    fun `changing the array given to a secret leaves it unchanged`() {
        val expected = byteArrayOf(1, 2, 3)
        val bytes = byteArrayOf(1, 2, 3)
        val secret = Secret(bytes)

        bytes[0] = 9
        val actual = secret.bytes()

        assertContentEquals(expected, actual)
    }

    @Test
    fun `changing the array a secret gives back leaves it unchanged`() {
        val expected = byteArrayOf(1, 2, 3)
        val secret = Secret(byteArrayOf(1, 2, 3))

        secret.bytes()[0] = 9
        val actual = secret.bytes()

        assertContentEquals(expected, actual)
    }

    @Test
    fun `the text form of a secret holds none of its bytes`() {
        val secret = Secret(byteArrayOf(11, 22, 33))

        val text = secret.toString()

        assertEquals("Secret(redacted)", text)
    }

    @Test
    fun `the text form of a secret does not follow its bytes`() {
        val one = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(9, 8, 7))

        val sameText = one.toString() == another.toString()

        assertTrue(sameText)
    }

    @Test
    fun `the text form of a hotp config holds none of the secret bytes`() {
        val config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(101, 102, 103)),
            counter = 0L,
        )

        val text = config.toString()
        val redacted = text.contains("Secret(redacted)")

        assertTrue(redacted)
    }

    @Test
    fun `the text form of a totp config holds none of the secret bytes`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(101, 102, 103)),
            period = 30.seconds,
        )

        val text = config.toString()
        val redacted = text.contains("Secret(redacted)")

        assertTrue(redacted)
    }
}
