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
}
