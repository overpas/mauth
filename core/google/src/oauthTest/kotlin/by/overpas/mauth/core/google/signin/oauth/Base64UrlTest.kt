package by.overpas.mauth.core.google.signin.oauth

import kotlin.test.Test
import kotlin.test.assertEquals

internal class Base64UrlTest {

    @Test
    fun `bytes are encoded with the url alphabet and without padding`() {
        val sut = byteArrayOf(-5, -1, -2, 1)
        val expected = "-__-AQ"

        val actual = sut.base64UrlEncode()

        assertEquals(expected, actual)
    }

    @Test
    fun `text without padding is decoded`() {
        val sut = "Pz8_Pw"
        val expected = Result.success("????")

        val actual = sut.base64UrlDecode()

        assertEquals(expected, actual)
    }

    @Test
    fun `text with padding is decoded`() {
        val sut = "Pz8_Pw=="
        val expected = Result.success("????")

        val actual = sut.base64UrlDecode()

        assertEquals(expected, actual)
    }
}
