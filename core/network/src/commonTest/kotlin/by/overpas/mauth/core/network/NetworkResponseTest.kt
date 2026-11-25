package by.overpas.mauth.core.network

import kotlin.test.Test
import kotlin.test.assertEquals

internal class NetworkResponseTest {

    @Test
    fun `the text form of a response does not hold its body`() {
        val sut = NetworkResponse("hidden")

        val text = sut.toString()

        assertEquals("NetworkResponse(redacted)", text)
    }
}
