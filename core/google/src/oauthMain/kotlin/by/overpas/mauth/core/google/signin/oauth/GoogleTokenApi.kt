package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.error.mapRequestFailure
import by.overpas.mauth.core.google.signin.oauth.response.TokenResponse
import by.overpas.mauth.core.google.url.formEncoded
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import dev.zacsweers.metro.Inject

private const val FORM_TYPE = "application/x-www-form-urlencoded"
private const val BAD_REQUEST = 400
private const val INVALID_GRANT = "invalid_grant"

@Inject
internal class GoogleTokenApi(
    private val networkClient: NetworkClient,
    private val jsonCodec: JsonCodec,
    private val oAuthClientCredentials: OAuthClientCredentials,
    private val googleOAuthConfig: GoogleOAuthConfig,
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
            put("client_id", oAuthClientCredentials.id)
            oAuthClientCredentials.secret?.let { put("client_secret", it) }
            putAll(parameters)
        }
        return networkClient
            .send(
                NetworkRequest(
                    method = NetworkMethod.POST,
                    url = googleOAuthConfig.tokenUrl,
                    headers = mapOf("Content-Type" to FORM_TYPE),
                    body = form.formEncoded(),
                ),
            )
            .fold(
                onSuccess = { response ->
                    jsonCodec.decode<TokenResponse>(response.body).mapRequestFailure()
                },
                onFailure = { failure -> Result.failure(failure.mapTokenFailure()) },
            )
    }

    private fun Throwable.mapTokenFailure(): GoogleException =
        if (this is NetworkException.Http && status == BAD_REQUEST && INVALID_GRANT in body) {
            GoogleException.NoAccess()
        } else {
            mapRequestFailure()
        }
}
