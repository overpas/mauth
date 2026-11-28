package by.overpas.mauth.core.google.url

import kotlin.test.Test
import kotlin.test.assertEquals

internal class FormBodyTest {

    @Test
    fun `a form body joins encoded pairs`() {
        val sut = linkedMapOf("a" to "1 2", "b" to "&")
        val expected = "a=1%202&b=%26"

        val actual = sut.formEncoded()

        assertEquals(expected, actual)
    }
}
