package by.overpas.mauth.feature.add.manual

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SecretValidatorTest {

    private val sut = SecretValidator()

    @Test
    fun `secret is valid`() {
        val secret = "JBSWY3DPFQQHO33SNRSCC"

        val error = sut.validate(secret)

        assertNull(error)
    }

    @Test
    fun `secret is empty`() {
        val secret = ""

        val error = sut.validate(secret)

        assertEquals(SecretError.Empty, error)
    }

    @Test
    fun `secret is invalid base32`() {
        val secret = "Hello, World!"

        val error = sut.validate(secret)

        assertEquals(SecretError.InvalidBase32, error)
    }

    @Test
    fun `spaces and lowercase are valid`() {
        val secret = "jbsw y3dp ehpk 3pxp"

        val error = sut.validate(secret)

        assertNull(error)
    }

    @Test
    fun `only spaces is Empty`() {
        val secret = "   "

        val error = sut.validate(secret)

        assertEquals(SecretError.Empty, error)
    }

    @Test
    fun `dash is InvalidBase32`() {
        val secret = "JBSW-Y3DP"

        val error = sut.validate(secret)

        assertEquals(SecretError.InvalidBase32, error)
    }

    @Test
    fun `complete key of valid characters is valid`() {
        val secret = "JBSWY3DPEHPK3PXP"

        val error = sut.validate(secret)

        assertNull(error)
    }

    @Test
    fun `key of 1 valid character is Incomplete`() {
        val secret = "J"

        val error = sut.validate(secret)

        assertEquals(SecretError.Incomplete, error)
    }

    @Test
    fun `key of 3 valid characters is Incomplete`() {
        val secret = "JBS"

        val error = sut.validate(secret)

        assertEquals(SecretError.Incomplete, error)
    }

    @Test
    fun `key of 6 valid characters is Incomplete`() {
        val secret = "jbsw y3"

        val error = sut.validate(secret)

        assertEquals(SecretError.Incomplete, error)
    }

    @Test
    fun `bad character in a key of incomplete length is InvalidBase32`() {
        val secret = "JB!"

        val error = sut.validate(secret)

        assertEquals(SecretError.InvalidBase32, error)
    }
}
