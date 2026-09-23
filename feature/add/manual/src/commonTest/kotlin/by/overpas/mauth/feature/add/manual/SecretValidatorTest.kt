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
}
