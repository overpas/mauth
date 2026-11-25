package by.overpas.mauth.core.google.signin.oauth

import java.net.Socket
import java.net.URI
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals

class LoopbackServerTest {

    private val sut = LoopbackServer()

    @Test
    fun `the callback of the browser is the response`() {
        val expected = "/?state=s&code=c"

        val response = sut.awaitCallback(
            urlFor = { redirectUri -> redirectUri },
            openBrowser = { uri -> thread { URI("$uri/?state=s&code=c").toURL().readText() } },
        )
        val actual = response.getOrNull()?.run { callbackUrl.removePrefix(redirectUri) }

        assertEquals(expected, actual)
    }

    @Test
    fun `a connection with no request does not stop the sign in`() {
        val expected = "/?state=s&code=c"

        val response = sut.awaitCallback(
            urlFor = { redirectUri -> redirectUri },
            openBrowser = { uri ->
                thread {
                    Socket(uri.host, uri.port).use {
                        URI("$uri/?state=s&code=c").toURL().readText()
                    }
                }
            },
        )
        val actual = response.getOrNull()?.run { callbackUrl.removePrefix(redirectUri) }

        assertEquals(expected, actual)
    }

    @Test
    fun `another request does not end the sign in`() {
        val expected = "/?error=access_denied"

        val response = sut.awaitCallback(
            urlFor = { redirectUri -> redirectUri },
            openBrowser = { uri ->
                Socket(uri.host, uri.port).use { socket ->
                    socket.getOutputStream().write(
                        "GET /favicon.ico HTTP/1.1\r\n".encodeToByteArray(),
                    )
                }
                thread { URI("$uri/?error=access_denied").toURL().readText() }
            },
        )
        val actual = response.getOrNull()?.run { callbackUrl.removePrefix(redirectUri) }

        assertEquals(expected, actual)
    }
}
