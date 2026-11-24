package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.mapGoogleFailure
import by.overpas.mauth.core.google.mapNetworkFailure
import by.overpas.mauth.core.google.oauth.request.formEncoded
import by.overpas.mauth.core.google.oauth.response.TokenResponse
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import dev.zacsweers.metro.Inject

private const val FORM_TYPE = "application/x-www-form-urlencoded"
private const val BAD_REQUEST = 400
private const val UNAUTHORIZED = 401

@Inject
internal class GoogleTokenApi(
    private val networkClient: NetworkClient,
    private val jsonCodec: JsonCodec,
    private val oAuthClient: OAuthClient,
    private val googleOAuthUrls: GoogleOAuthUrls,
) {

    suspend fun exchange(
        code: String,
        verifier: String,
        redirectUri: String,
    ): Result<TokenResponse> =
        request(
            "grant_type" to "authorization_code",
            "code" to code,
            "code_verifier" to verifier,
            "redirect_uri" to redirectUri,
        )

    suspend fun refresh(refreshToken: String): Result<TokenResponse> =
        request(
            "grant_type" to "refresh_token",
            "refresh_token" to refreshToken,
        )

    private suspend fun request(vararg parameters: Pair<String, String>): Result<TokenResponse> {
        val form = buildMap {
            put("client_id", oAuthClient.id)
            oAuthClient.secret?.let { put("client_secret", it) }
            putAll(parameters)
        }
        return networkClient
            .send(
                NetworkRequest(
                    method = NetworkMethod.POST,
                    url = googleOAuthUrls.token,
                    headers = mapOf("Content-Type" to FORM_TYPE),
                    body = form.formEncoded(),
                ),
            )
            .fold(
                onSuccess = { response ->
                    jsonCodec.decode<TokenResponse>(response.body).mapGoogleFailure()
                },
                onFailure = { failure -> Result.failure(failure.mapTokenFailure()) },
            )
    }

    private fun Throwable.mapTokenFailure(): Throwable =
        if (this is NetworkException.Http && (status == BAD_REQUEST || status == UNAUTHORIZED)) {
            GoogleException.NoAccess()
        } else {
            mapNetworkFailure()
        }
}
