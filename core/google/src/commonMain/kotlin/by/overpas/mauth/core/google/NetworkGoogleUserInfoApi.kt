package by.overpas.mauth.core.google

import by.overpas.mauth.core.google.response.EmailClaim
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import dev.zacsweers.metro.Inject

@Inject
internal class NetworkGoogleUserInfoApi(
    private val networkClient: NetworkClient,
    private val jsonCodec: JsonCodec,
    private val googleUserInfoUrls: GoogleUserInfoUrls,
) : GoogleUserInfoApi {

    override suspend fun emailOf(accessToken: String): Result<String> =
        networkClient
            .send(
                NetworkRequest(
                    method = NetworkMethod.GET,
                    url = googleUserInfoUrls.userInfo,
                    headers = mapOf("Authorization" to "Bearer $accessToken"),
                ),
            )
            .fold(
                onSuccess = { response -> jsonCodec.decode<EmailClaim>(response.body) },
                onFailure = { failure -> Result.failure(failure.mapNetworkFailure()) },
            )
            .flatMap { claim ->
                claim.email
                    ?.let { email -> Result.success(email) }
                    ?: Result.failure(GoogleException.NoAccess())
            }
}
