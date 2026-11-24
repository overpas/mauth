package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.GoogleUserInfoApi
import by.overpas.mauth.core.google.mapGoogleFailure
import by.overpas.mauth.core.google.mapNetworkFailure
import by.overpas.mauth.core.google.oauth.request.formEncoded
import by.overpas.mauth.core.google.oauth.response.TokenResponse
import by.overpas.mauth.core.google.response.EmailClaim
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
private const val ID_TOKEN_PARTS = 3

@Inject
internal class GoogleTokenApi(
    private val networkClient: NetworkClient,
    private val jsonCodec: JsonCodec,
    private val oAuthClient: OAuthClient,
    private val googleOAuthUrls: GoogleOAuthUrls,
    private val googleUserInfoApi: GoogleUserInfoApi,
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

    suspend fun emailOf(
        accessToken: String,
        idToken: String?,
    ): Result<String> =
        idToken?.let(::emailFromIdToken)
            ?.let { email -> Result.success(email) }
            ?: googleUserInfoApi.emailOf(accessToken)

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

    private fun emailFromIdToken(idToken: String): String? {
        val parts = idToken.split('.')
        return if (parts.size == ID_TOKEN_PARTS) {
            jsonCodec.decode<EmailClaim>(
                decodeUrlSafe(parts[1]).decodeToString(),
            ).getOrNull()?.email
        } else {
            null
        }
    }

    private fun Throwable.mapTokenFailure(): Throwable =
        if (this is NetworkException.Http && (status == BAD_REQUEST || status == UNAUTHORIZED)) {
            GoogleException.NoAccess()
        } else {
            mapNetworkFailure()
        }
}
