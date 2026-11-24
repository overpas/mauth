package by.overpas.mauth.core.network

import kotlin.test.Test
import kotlin.test.assertEquals

internal class NetworkRequestTest {

    @Test
    fun `the text form of a request holds only its method host and path`() {
        val sut = NetworkRequest(
            method = NetworkMethod.POST,
            url = "https://user:hidden@example.com/files/f1?token=hidden#hidden",
            headers = mapOf("Authorization" to "Bearer hidden"),
            body = "hidden",
        )

        val text = sut.toString()

        assertEquals("NetworkRequest(POST example.com/files/f1)", text)
    }

    @Test
    fun `the text form of a request does not hold a url that cannot be read`() {
        val sut = NetworkRequest(method = NetworkMethod.GET, url = "https://example.com:hidden/")

        val text = sut.toString()

        assertEquals("NetworkRequest(GET redacted)", text)
    }
}
