package by.overpas.mauth.core.google

import by.overpas.mauth.core.google.response.EmailClaim
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode

internal class GoogleUserInfoApi(
    private val network: NetworkClient,
    private val codec: JsonCodec,
    private val url: String,
) {

    suspend fun emailOf(accessToken: String): Result<String> =
        network
            .send(
                NetworkRequest(
                    method = NetworkMethod.GET,
                    url = url,
                    headers = mapOf("Authorization" to "Bearer $accessToken"),
                ),
            )
            .fold(
                onSuccess = { response -> codec.decode<EmailClaim>(response.body) },
                onFailure = { failure -> Result.failure(failure.toGoogleException()) },
            )
            .flatMap { claim ->
                claim.email
                    ?.let { email -> Result.success(email) }
                    ?: Result.failure(GoogleException.NoAccess())
            }
}
