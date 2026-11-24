package by.overpas.mauth.core.google.account

import by.overpas.mauth.core.google.account.response.EmailClaim
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.error.mapRequestFailure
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

    override suspend fun accountOf(accessToken: AccessToken): Result<GoogleAccount> =
        networkClient
            .send(
                NetworkRequest(
                    method = NetworkMethod.GET,
                    url = googleUserInfoUrls.userInfo,
                    headers = mapOf("Authorization" to "Bearer ${accessToken.value}"),
                ),
            )
            .flatMap { response -> jsonCodec.decode<EmailClaim>(response.body) }
            .mapRequestFailure()
            .flatMap { claim ->
                claim.email
                    ?.let { email -> Result.success(GoogleAccount(email)) }
                    ?: Result.failure(GoogleException.NoAccess())
            }
}
