package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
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

        assertEquals(one.hashCode(), another.hashCode())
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
        val secret = Secret(byteArrayOf(1, 2, 3))

        assertContentEquals(byteArrayOf(1, 2, 3), secret.bytes())
    }

    @Test
    fun `changing the array given to a secret leaves it unchanged`() {
        val bytes = byteArrayOf(1, 2, 3)
        val secret = Secret(bytes)

        bytes[0] = 9

        assertContentEquals(byteArrayOf(1, 2, 3), secret.bytes())
    }

    @Test
    fun `changing the array a secret gives back leaves it unchanged`() {
        val secret = Secret(byteArrayOf(1, 2, 3))

        secret.bytes()[0] = 9

        assertContentEquals(byteArrayOf(1, 2, 3), secret.bytes())
    }

    @Test
    fun `the text form of a secret holds none of its bytes`() {
        val secret = Secret(byteArrayOf(11, 22, 33))

        val text = secret.toString()

        assertFalse(text.contains("11"))
        assertFalse(text.contains("22"))
        assertFalse(text.contains("33"))
    }

    @Test
    fun `the text form of a secret does not follow its bytes`() {
        val one = Secret(byteArrayOf(1, 2, 3))
        val another = Secret(byteArrayOf(9, 8, 7))

        assertEquals(one.toString(), another.toString())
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

        assertFalse(text.contains("101"))
        assertFalse(text.contains("102"))
        assertFalse(text.contains("103"))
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

        assertFalse(text.contains("101"))
        assertFalse(text.contains("102"))
        assertFalse(text.contains("103"))
    }
}
