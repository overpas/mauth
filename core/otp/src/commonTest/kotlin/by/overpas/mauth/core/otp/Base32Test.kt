package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Base32Test {

    @Test
    fun `string base32 encoded and decoded correctly`() {
        val sut = { string: String ->
            string.encodeToByteArray()
                .base32EncodeNoPadding()
                .base32DecodeNoPadding()
                .decodeToString()
        }
        val string = "Hello, World!"

        val actual = sut(string)

        assertEquals(string, actual)
    }

    @Test
    fun `fails to base32 decode invalid string`() {
        val sut = String::base32DecodeNoPadding

        val actual = runCatching { "Hello, World!".sut() }

        assertTrue(actual.isFailure)
    }
}
