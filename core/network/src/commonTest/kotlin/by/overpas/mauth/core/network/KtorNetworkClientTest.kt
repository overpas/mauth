package by.overpas.mauth.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertIs

internal class KtorNetworkClientTest {

    private val getRequest = NetworkRequest(NetworkMethod.GET, "https://example.com/a")

    @Test
    fun `success status gives the body`() =
        runTest {
            MockEngine { respond(content = "hello", status = HttpStatusCode.OK) }.use { engine ->
                HttpClient(engine) { installDefaults() }.use { client ->
                    val sut = KtorNetworkClient(client)
                    val expected = NetworkResponse(status = 200, body = "hello")

                    val actual = sut.send(getRequest).getOrNull()

                    assertEquals(expected, actual)
                }
            }
        }

    @Test
    fun `request is sent with method headers and body`() =
        runTest {
            MockEngine { respond(content = "", status = HttpStatusCode.OK) }.use { engine ->
                HttpClient(engine) { installDefaults() }.use { client ->
                    val sut = KtorNetworkClient(client)
                    val request = NetworkRequest(
                        method = NetworkMethod.POST,
                        url = "https://example.com/post",
                        headers = mapOf(
                            "Authorization" to "Bearer token",
                            "Content-Type" to "application/json",
                        ),
                        body = """{"a":1}""",
                    )
                    val expected = listOf<Any?>(
                        "POST",
                        "https://example.com/post",
                        "Bearer token",
                        ContentType.Application.Json,
                        """{"a":1}""",
                    )

                    sut.send(request)
                    val sent = engine.requestHistory.single()
                    val actual = listOf(
                        sent.method.value,
                        sent.url.toString(),
                        sent.headers["Authorization"],
                        sent.body.contentType,
                        sent.body.toByteArray().decodeToString(),
                    )

                    assertEquals(expected, actual)
                }
            }
        }

    @Test
    fun `client error gives http failure with status and body`() =
        runTest {
            MockEngine { respond(content = "denied", status = HttpStatusCode.Forbidden) }
                .use { engine ->
                    HttpClient(engine) { installDefaults() }.use { client ->
                        val sut = KtorNetworkClient(client)
                        val expected = 403 to "denied"

                        val failure = sut.send(getRequest).exceptionOrNull()
                        val actual = if (failure is NetworkException.Http) {
                            failure.status to failure.body
                        } else {
                            null
                        }

                        assertEquals(expected, actual)
                    }
                }
        }

    @Test
    fun `server error gives http failure`() =
        runTest {
            MockEngine { respond(content = "oops", status = HttpStatusCode.BadGateway) }
                .use { engine ->
                    HttpClient(engine) { installDefaults() }.use { client ->
                        val sut = KtorNetworkClient(client)
                        val expected = 502

                        val failure = sut.send(getRequest).exceptionOrNull()
                        val actual = if (failure is NetworkException.Http) {
                            failure.status
                        } else {
                            null
                        }

                        assertEquals(expected, actual)
                    }
                }
        }

    @Test
    fun `connection error gives no connection failure`() =
        runTest {
            MockEngine { throw IOException("offline") }.use { engine ->
                HttpClient(engine) { installDefaults() }.use { client ->
                    val sut = KtorNetworkClient(client)

                    val actual = sut.send(getRequest).exceptionOrNull()

                    assertIs<NetworkException.NoConnection>(actual)
                }
            }
        }

    @Test
    fun `timeout gives timeout failure`() =
        runTest {
            MockEngine { throw HttpRequestTimeoutException("https://example.com/a", 1L) }
                .use { engine ->
                    HttpClient(engine) { installDefaults() }.use { client ->
                        val sut = KtorNetworkClient(client)

                        val actual = sut.send(getRequest).exceptionOrNull()

                        assertIs<NetworkException.Timeout>(actual)
                    }
                }
        }

    @Test
    fun `endless redirect gives unknown failure`() =
        runTest {
            MockEngine { request ->
                respond(
                    content = "",
                    status = HttpStatusCode.Found,
                    headers = headersOf(HttpHeaders.Location, request.url.toString()),
                )
            }.use { engine ->
                HttpClient(engine) { installDefaults() }.use { client ->
                    val sut = KtorNetworkClient(client)

                    val actual = sut.send(getRequest).exceptionOrNull()

                    assertIs<NetworkException.Unknown>(actual)
                }
            }
        }

    @Test
    fun `unreadable content type of the answer gives unknown failure`() =
        runTest {
            MockEngine {
                respond(
                    content = "hello",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "json"),
                )
            }.use { engine ->
                HttpClient(engine) { installDefaults() }.use { client ->
                    val sut = KtorNetworkClient(client)

                    val actual = sut.send(getRequest).exceptionOrNull()

                    assertIs<NetworkException.Unknown>(actual)
                }
            }
        }

    @Test
    fun `an illegal state is not hidden`() =
        runTest {
            MockEngine { error("bug") }.use { engine ->
                HttpClient(engine) { installDefaults() }.use { client ->
                    val sut = KtorNetworkClient(client)

                    val actual = assertFails { sut.send(getRequest) }

                    assertIs<IllegalStateException>(actual)
                }
            }
        }
}
