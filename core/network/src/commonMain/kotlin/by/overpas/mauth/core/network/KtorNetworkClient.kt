package by.overpas.mauth.core.network

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess

internal class KtorNetworkClient(private val httpClient: HttpClient) : NetworkClient {

    override suspend fun send(request: NetworkRequest): Result<NetworkResponse> =
        catchingNetworkErrors {
            val response = httpClient.request(request.url) {
                method = HttpMethod.parse(request.method.name)
                request.headers
                    .filterKeys { name -> !name.equals(HttpHeaders.ContentType, ignoreCase = true) }
                    .forEach { (name, value) -> header(name, value) }
                request.body?.let { body ->
                    setBody(TextContent(body, request.contentType()))
                }
            }
            val body = response.bodyAsText()
            if (response.status.isSuccess()) {
                NetworkResponse(status = response.status.value, body = body)
            } else {
                throw NetworkException.Http(status = response.status.value, body = body)
            }
        }

    private fun NetworkRequest.contentType(): ContentType {
        val value = headers.entries
            .firstOrNull { (name, _) -> name.equals(HttpHeaders.ContentType, ignoreCase = true) }
            ?.value
        return if (value == null) ContentType.Text.Plain else ContentType.parse(value)
    }
}
