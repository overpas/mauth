package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class Base32Test {

    @Test
    fun `string base32 encoded and decoded correctly`() {
        val string = "Hello, World!"

        val encoded = string.encodeToByteArray().base32EncodeNoPadding()
        val decoded = encoded.base32DecodeNoPadding().decodeToString()

        assertEquals(string, decoded)
    }

    @Test
    fun `fails to base32 decode invalid string`() {
        assertFails {
            "Hello, World!".base32DecodeNoPadding()
        }
    }
}
