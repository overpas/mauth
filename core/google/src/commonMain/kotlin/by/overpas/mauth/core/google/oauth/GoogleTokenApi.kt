package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.oauth.request.toFormBody
import by.overpas.mauth.core.google.oauth.response.EmailClaim
import by.overpas.mauth.core.google.oauth.response.TokenResponse
import by.overpas.mauth.core.google.toGoogleException
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode

private const val FORM_TYPE = "application/x-www-form-urlencoded"
private const val BAD_REQUEST = 400
private const val UNAUTHORIZED = 401
private const val ID_TOKEN_PARTS = 3

internal class GoogleTokenApi(
    private val network: NetworkClient,
    private val codec: JsonCodec,
    private val client: OAuthClient,
    private val urls: GoogleOAuthUrls,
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
    ): Result<String> {
        val fromIdToken = idToken?.let(::emailFromIdToken)
        return if (fromIdToken != null) {
            Result.success(fromIdToken)
        } else {
            network
                .send(
                    NetworkRequest(
                        method = NetworkMethod.GET,
                        url = urls.userInfo,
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
    }

    private suspend fun request(vararg parameters: Pair<String, String>): Result<TokenResponse> {
        val form = buildMap {
            put("client_id", client.id)
            client.secret?.let { put("client_secret", it) }
            putAll(parameters)
        }
        return network
            .send(
                NetworkRequest(
                    method = NetworkMethod.POST,
                    url = urls.token,
                    headers = mapOf("Content-Type" to FORM_TYPE),
                    body = form.toFormBody(),
                ),
            )
            .fold(
                onSuccess = { response -> codec.decode<TokenResponse>(response.body) },
                onFailure = { failure -> Result.failure(failure.toTokenException()) },
            )
    }

    private fun emailFromIdToken(idToken: String): String? {
        val parts = idToken.split('.')
        return if (parts.size == ID_TOKEN_PARTS) {
            codec.decode<EmailClaim>(decodeUrlSafe(parts[1]).decodeToString()).getOrNull()?.email
        } else {
            null
        }
    }

    private fun Throwable.toTokenException(): Throwable =
        if (this is NetworkException.Http && (status == BAD_REQUEST || status == UNAUTHORIZED)) {
            GoogleException.NoAccess()
        } else {
            toGoogleException()
        }
}
